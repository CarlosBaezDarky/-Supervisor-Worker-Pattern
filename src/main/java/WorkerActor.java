import akka.actor.AbstractActor;
import akka.event.Logging;
import akka.event.LoggingAdapter;

public class WorkerActor extends AbstractActor {
    private final LoggingAdapter log = Logging.getLogger(getContext().getSystem(), this);

    @Override
    public Receive createReceive() {
        return receiveBuilder()
            .match(Task.class, task -> {
                log.info("Procesando tarea: {} + {}", task.a, task.b);
                
                // Simular un fallo aleatorio (30% de probabilidad)
                if (Math.random() < 0.3) {
                    throw new RuntimeException("¡Error simulado en el worker!");
                }

                int result = task.a + task.b;
                getSender().tell(result, getSelf());
            })
            .build();
    }

    @Override
    public void preRestart(Throwable reason, scala.Option<Object> message) {
        log.error("Worker reiniciándose debido a: {}", reason.getMessage());
    }
}