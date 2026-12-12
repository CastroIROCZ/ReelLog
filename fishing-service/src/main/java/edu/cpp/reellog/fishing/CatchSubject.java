package edu.cpp.reellog.fishing;

import edu.cpp.reellog.contracts.CatchEvent;

import org.springframework.stereotype.Component;

import java.util.List;

// observer pattern: synchronous in-process observers participate in the diary transaction
interface CatchObserver {
    void changed(CatchEvent event);
}

@Component
class CatchSubject {
    private final List<CatchObserver> observers;

    CatchSubject(List<CatchObserver> observers) {
        this.observers = List.copyOf(observers);
    }

    void notifyObservers(CatchEvent event) {
        for (CatchObserver observer : observers) observer.changed(event);
    }
}
