package org.example;

public class PedidoNaoEncontradoException extends RuntimeException {
    public PedidoNaoEncontradoException(int idPedido) {
        super("Pedido " + idPedido + " não encontrado");
    }
}
