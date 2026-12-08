package org.example;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class PedidoRepositoryJdbc {

    private Connection abrir() throws SQLException {
        return ConnectionFactory.getInstancia().getConnection();
    }

    public int registrarPedido(int idCliente, List<ItemPedido> itens) throws SQLException {
        try (Connection conn = abrir()) {
            conn.setAutoCommit(false);
            try {
                int idPedido;
                try (PreparedStatement ps = conn.prepareStatement(
                        "INSERT INTO pedido (id_cliente) VALUES (?) RETURNING id_pedido")) {
                    ps.setInt(1, idCliente);
                    try (ResultSet rs = ps.executeQuery()) {
                        rs.next();
                        idPedido = rs.getInt(1);
                    }
                }
                for (ItemPedido item : itens) {
                    executar(conn, "INSERT INTO item_pedido VALUES (?, ?, ?)",
                            idPedido, item.idProduto(), item.quantidade());
                    executar(conn, "UPDATE produto SET estoque = estoque - ? WHERE id_produto = ?",
                            item.quantidade(), item.idProduto());
                }
                conn.commit();
                return idPedido;
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        }
    }

    public Optional<Pedido> buscarPorId(int idPedido) throws SQLException {
        try (Connection conn = abrir();
             PreparedStatement ps = conn.prepareStatement(
                     "SELECT id_cliente FROM pedido WHERE id_pedido = ?")) {
            ps.setInt(1, idPedido);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(new Pedido(idPedido, rs.getInt(1))) : Optional.empty();
            }
        }
    }

    public List<ItemPedido> listarItensDoPedido(int idPedido) throws SQLException {
        try (Connection conn = abrir()) {
            return listarItens(conn, idPedido);
        }
    }

    public void cancelarPedido(int idPedido) throws SQLException {
        try (Connection conn = abrir()) {
            conn.setAutoCommit(false);
            try {
                try (PreparedStatement ps = conn.prepareStatement(
                        "SELECT 1 FROM pedido WHERE id_pedido = ? FOR UPDATE")) {
                    ps.setInt(1, idPedido);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) throw new PedidoNaoEncontradoException(idPedido);
                    }
                }
                for (ItemPedido item : listarItens(conn, idPedido)) {
                    executar(conn, "UPDATE produto SET estoque = estoque + ? WHERE id_produto = ?",
                            item.quantidade(), item.idProduto());
                }
                executar(conn, "DELETE FROM item_pedido WHERE id_pedido = ?", idPedido);
                executar(conn, "DELETE FROM pedido WHERE id_pedido = ?", idPedido);
                conn.commit();
            } catch (SQLException | RuntimeException e) {
                conn.rollback();
                throw e;
            }
        }
    }

    private List<ItemPedido> listarItens(Connection conn, int idPedido) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(
                "SELECT id_produto, quantidade FROM item_pedido WHERE id_pedido = ? ORDER BY id_produto")) {
            ps.setInt(1, idPedido);
            try (ResultSet rs = ps.executeQuery()) {
                List<ItemPedido> itens = new ArrayList<>();
                while (rs.next()) itens.add(new ItemPedido(rs.getInt(1), rs.getInt(2)));
                return itens;
            }
        }
    }

    private void executar(Connection conn, String sql, int... params) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            for (int i = 0; i < params.length; i++) ps.setInt(i + 1, params[i]);
            ps.executeUpdate();
        }
    }

    public int consultarEstoque(int idProduto) throws SQLException {
        try (Connection conn = abrir();
             PreparedStatement ps = conn.prepareStatement(
                     "SELECT estoque FROM produto WHERE id_produto = ?")) {
            ps.setInt(1, idProduto);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }
}
