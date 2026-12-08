package org.example;

import org.junit.jupiter.api.Test;

import java.sql.SQLException;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class PedidoRepositoryTest {

    private final PedidoRepositoryJdbc repository = new PedidoRepositoryJdbc();

    @Test
    void deveCancelarPedidoEDevolverEstoque() throws SQLException {

        int quantidade = 3;
        int estoqueAntes = repository.consultarEstoque(1);

        int idPedido = repository.registrarPedido(
                1,
                List.of(new ItemPedido(1, quantidade))
        );

        repository.cancelarPedido(idPedido);

        int estoqueDepois = repository.consultarEstoque(1);

        assertEquals(
                estoqueAntes,
                estoqueDepois,
                "O estoque deve voltar ao valor anterior ao pedido."
        );

        assertTrue(
                repository.buscarPorId(idPedido).isEmpty(),
                "O pedido deve ser removido."
        );

        assertTrue(
                repository.listarItensDoPedido(idPedido).isEmpty(),
                "Os itens do pedido devem ser removidos."
        );
    }

    @Test
    void deveLancarExcecaoAoCancelarPedidoInexistente() {

        assertThrows(
                PedidoNaoEncontradoException.class,
                () -> repository.cancelarPedido(-1)
        );
    }
}