package org.example;

import java.sql.SQLException;

public class PedidoService {
    private final PedidoRepositoryJdbc repository;

    public PedidoService(PedidoRepositoryJdbc repository) {
        this.repository = repository;
    }

    public void cancelarPedido(int idPedido) throws SQLException {
        repository.cancelarPedido(idPedido);
    }
}
