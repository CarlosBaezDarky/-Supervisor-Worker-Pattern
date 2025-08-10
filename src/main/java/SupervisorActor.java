import akka.actor.AbstractActor;
import akka.actor.OneForOneStrategy;
import akka.actor.Props;
import akka.actor.SupervisorStrategy;
import scala.concurrent.duration.Duration;

import static akka.actor.SupervisorStrategy.restart;

public class SupervisorActor extends AbstractActor {
    // Estrategia: Reiniciar el worker si falla
    private static SupervisorStrategy strategy =
        new OneForOneStrategy(
            10, // Máximo número de reintentos
            Duration.create("1 minute"),
            cause -> restart());

    @Override
    public SupervisorStrategy supervisorStrategy() {
        return strategy;
    }

    @Override
    public Receive createReceive() {
        return receiveBuilder()
            .match(CreateWorker.class, msg -> {
                ActorRef worker = getContext().actorOf(Props.create(WorkerActor.class));
                getSender().tell(worker, getSelf());
            })
            .build();
    }
}