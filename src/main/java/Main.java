import akka.actor.ActorRef;
import akka.actor.ActorSystem;
import messages.CreateWorker;
import messages.Task;

public class Main {
    public static void main(String[] args) {
        // Crear el sistema de actores
        ActorSystem system = ActorSystem.create("ActorSystemExample");

        // Crear el supervisor
        ActorRef supervisor = system.actorOf(Props.create(SupervisorActor.class), "supervisor");

        // Crear un worker y enviarle tareas
        supervisor.tell(new CreateWorker(), ActorRef.noSender());

        // Enviar 10 tareas de ejemplo (algunas fallarán)
        for (int i = 0; i < 10; i++) {
            ActorRef worker = (ActorRef) Patterns.ask(supervisor, new CreateWorker(), 1000)
                .toCompletableFuture()
                .join();

            worker.tell(new Task(i, i + 1), ActorRef.noSender());
        }

        // Terminar el sistema después de 5 segundos
        system.scheduler().scheduleOnce(
            Duration.create(5, TimeUnit.SECONDS),
            () -> system.terminate(),
            system.dispatcher()
        );
    }
}