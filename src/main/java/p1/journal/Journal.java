package p1.journal;

import net.runelite.api.QuestState;

/** Consecutive samples for one quest, one uninterrupted player session. */
final class Journal
{
    private QuestState previous;
    private int previousStage;
    private int previousCount;
    private boolean baseline;
    private boolean stopped;

    boolean stopped()
    {
        return stopped;
    }

    String observe(QuestState state, boolean rune, int stage, int count)
    {
        if (stopped)
        {
            throw new IllegalStateException("Start a fresh journal");
        }
        boolean stable = previous == state && previousStage == stage && previousCount == count;
        previous = state;
        previousStage = stage;
        previousCount = count;

        if (rune)
        {
            boolean initial = state == QuestState.NOT_STARTED && stage == 0 && count == 0;
            boolean accepted = state == QuestState.IN_PROGRESS && stage == 1 && count == 1;
            if (!initial && !accepted)
            {
                baseline = false;
            }
            if (stable && initial)
            {
                baseline = true;
            }
            if (stable && accepted && baseline)
            {
                stopped = true;
                return "Quest start observed\n\nStage 0 to 1\nAir talismans  0 to 1\n\nBoth readings held for two ticks. Tracking stopped.";
            }
        }
        if (!stable)
        {
            return "Waiting for a second matching reading…";
        }
        if (state == QuestState.FINISHED)
        {
            stopped = true;
            return "Quest complete\n\nTracking stopped.";
        }
        String status = state == QuestState.NOT_STARTED ? "Not started" : "In progress";
        if (!rune)
        {
            return status + "\n\nConfirmed on two successive ticks.";
        }
        return status + "\n\nStage  " + stage + "\nAir talismans  " + count + "\n\n"
            + (baseline ? "Starting state recorded. Watching for the quest to begin."
                : "No matching start observed. Check your in-game journal.");
    }
}
