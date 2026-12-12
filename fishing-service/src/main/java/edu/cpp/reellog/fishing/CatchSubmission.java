package edu.cpp.reellog.fishing;

import edu.cpp.reellog.contracts.CatchEvent;

// template method: save first, then apply publication policy
abstract class CatchSubmission {
    private final DiaryRepository repository;
    final CatchSubject subject;

    CatchSubmission(DiaryRepository repository, CatchSubject subject) {
        this.repository = repository;
        this.subject = subject;
    }

    final DiaryEntry submit(DiaryEntry entry, boolean wasPublic) {
        DiaryEntry saved = repository.save(entry);
        afterSave(saved, wasPublic);
        return saved;
    }

    abstract void afterSave(DiaryEntry entry, boolean wasPublic);

    static class Public extends CatchSubmission {
        Public(DiaryRepository r, CatchSubject s) {
            super(r, s);
        }

        void afterSave(DiaryEntry e, boolean wasPublic) {
            subject.notifyObservers(new CatchEvent(e.id, e.eventVersion, e.publicView()));
        }
    }

    static class Private extends CatchSubmission {
        Private(DiaryRepository r, CatchSubject s) {
            super(r, s);
        }

        void afterSave(DiaryEntry e, boolean wasPublic) {
            if (wasPublic) subject.notifyObservers(new CatchEvent(e.id, e.eventVersion, null));
        }
    }
}
