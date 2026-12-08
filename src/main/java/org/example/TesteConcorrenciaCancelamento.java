package org.example;

import java.util.List;
import java.util.concurrent.CountDownLatch;

public class TesteConcorrenciaCancelamento {
    public static void main(String[] args) throws Exception {
        PedidoRepositoryJdbc repository = new PedidoRepositoryJdbc();
        PedidoService service = new PedidoService(repository);

        int idPedido = repository.registrarPedido(1, List.of(new ItemPedido(1, 3)));
        int antes = repository.consultarEstoque(1);
        System.out.println("Pedido " + idPedido + " criado. Estoque antes: " + antes);

        CountDownLatch largada = new CountDownLatch(1);
        Runnable tarefa = () -> {
            String nome = Thread.currentThread().getName();
            try {
                largada.await();
                service.cancelarPedido(idPedido);
                System.out.println(nome + ": cancelou com sucesso");
            } catch (PedidoNaoEncontradoException e) {
                System.out.println(nome + ": PedidoNaoEncontradoException - " + e.getMessage());
            } catch (Exception e) {
                System.out.println(nome + ": erro inesperado - " + e);
            }
        };

        Thread a = new Thread(tarefa, "Thread A");
        Thread b = new Thread(tarefa, "Thread B");
        a.start();
        b.start();
        largada.countDown();
        a.join();
        b.join();

        int depois = repository.consultarEstoque(1);
        System.out.println("Estoque depois: " + depois + " (devolvido: " + (depois - antes) + ", esperado: 3)");
    }
}
