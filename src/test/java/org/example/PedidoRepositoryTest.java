package org.example;

import org.junit.jupiter.api.Test;

import java.sql.SQLException;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class PedidoRepositoryTest {

    private final PedidoRepositoryJdbc repository = new PedidoRepositoryJdbc();

    @Test
    void deveCancelarPedidoEDevolverEstoque() throws SQLException {

        // Arrange: registra um pedido com 3 unidades do produto 1
        int quantidade = 3;
        int estoqueAntes = repository.consultarEstoque(1);

        int idPedido = repository.registrarPedido(
                1,
                List.of(new ItemPedido(1, quantidade))
        );

        // Act: cancela o pedido
        repository.cancelarPedido(idPedido);

        // Assert: verifica a devolução do estoque
        int estoqueDepois = repository.consultarEstoque(1);

        assertEquals(
                estoqueAntes,
                estoqueDepois - quantidade,
                "O estoque deve ser devolvido corretamente."
        );

        // Verifica se o pedido foi removido
        assertTrue(
                repository.buscarPorId(idPedido).isEmpty(),
                "O pedido deve ser removido."
        );

        // Verifica se os itens também foram removidos
        assertTrue(
                repository.listarItensDoPedido(idPedido).isEmpty(),
                "Os itens do pedido devem ser removidos."
        );
    }

    @Test
    void deveLancarExcecaoAoCancelarPedidoInexistente() {

        // Act + Assert
        assertThrows(
                PedidoNaoEncontradoException.class,
                () -> repository.cancelarPedido(-1)
        );
    }
}