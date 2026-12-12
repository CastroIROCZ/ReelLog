package edu.cpp.reellog.community;

import edu.cpp.reellog.contracts.Broker;

import org.springframework.amqp.core.*;
import org.springframework.context.annotation.*;

@Configuration
class BrokerConfig {
    @Bean
    DirectExchange catchesExchange() {
        return new DirectExchange(Broker.EXCHANGE, true, false);
    }

    @Bean
    Queue catchesQueue() {
        return QueueBuilder.durable(Broker.QUEUE)
                .deadLetterExchange("")
                .deadLetterRoutingKey(Broker.DEAD)
                .build();
    }

    @Bean
    Queue deadQueue() {
        return QueueBuilder.durable(Broker.DEAD).build();
    }

    @Bean
    Binding catchesBinding(
            @org.springframework.beans.factory.annotation.Qualifier("catchesQueue")
                    Queue catchesQueue,
            DirectExchange catchesExchange) {
        return BindingBuilder.bind(catchesQueue).to(catchesExchange).with(Broker.KEY);
    }
}
