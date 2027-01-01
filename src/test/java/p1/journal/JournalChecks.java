package p1.journal;

import static net.runelite.api.QuestState.FINISHED;
import static net.runelite.api.QuestState.IN_PROGRESS;
import static net.runelite.api.QuestState.NOT_STARTED;

import javax.swing.SwingUtilities;
import net.runelite.api.QuestState;
import net.runelite.api.gameval.ItemID;
import net.runelite.api.gameval.VarPlayerID;

/** Offline checks. No client session is needed. */
public final class JournalChecks
{
    private static void require(boolean condition)
    {
        if (!condition)
        {
            throw new AssertionError();
        }
    }

    private static Journal started()
    {
        Journal journal = new Journal();
        journal.observe(NOT_STARTED, true, 0, 0);
        require(journal.observe(NOT_STARTED, true, 0, 0).contains("Starting state"));
        return journal;
    }

    private static void reject(Journal journal)
    {
        journal.observe(IN_PROGRESS, true, 1, 1);
        journal.observe(IN_PROGRESS, true, 1, 1);
        require(!journal.stopped());
    }

    public static void main(String[] args) throws Exception
    {
        require(VarPlayerID.RUNEMYSTERIES == 63 && ItemID.AIR_TALISMAN == 1438);
        Journal journal = started();
        journal.observe(IN_PROGRESS, true, 1, 1);
        require(!journal.stopped());
        require(journal.observe(IN_PROGRESS, true, 1, 1).contains("Quest start observed"));
        require(journal.stopped());

        reject(new Journal());
        // A transient stage change followed by a rollback breaks continuity.
        Journal rollback = started();
        rollback.observe(IN_PROGRESS, true, 1, 1);
        rollback.observe(NOT_STARTED, true, 0, 0);
        reject(rollback);

        Journal recovered = started();
        recovered.observe(IN_PROGRESS, true, 1, 1);
        recovered.observe(NOT_STARTED, true, 0, 0);
        recovered.observe(NOT_STARTED, true, 0, 0);
        recovered.observe(IN_PROGRESS, true, 1, 1);
        require(!recovered.stopped());
        require(recovered.observe(IN_PROGRESS, true, 1, 1).contains("Quest start observed"));
        require(recovered.stopped());

        Journal single = new Journal();
        single.observe(NOT_STARTED, true, 0, 0);
        reject(single);
        for (QuestState state : QuestState.values())
        {
            for (int stage = 0; stage <= 2; stage++)
            {
                for (int count = 0; count <= 2; count++)
                {
                    if ((state == NOT_STARTED && stage == 0 && count == 0)
                        || (state == IN_PROGRESS && stage == 1 && count == 1))
                    {
                        continue;
                    }
                    Journal interrupted = started();
                    interrupted.observe(state, true, stage, count);
                    reject(interrupted);
                }
            }
        }
        Journal ordinary = new Journal();
        ordinary.observe(IN_PROGRESS, false, 0, 0);
        require(ordinary.observe(IN_PROGRESS, false, 0, 0).startsWith("In progress"));
        ordinary.observe(FINISHED, false, 0, 0);
        require(!ordinary.stopped());
        ordinary.observe(FINISHED, false, 0, 0);
        require(ordinary.stopped());
        SwingUtilities.invokeAndWait(() -> new JournalPanel(q -> {}).display("Ready", false));
        System.out.println("Journal checks passed");
    }
}
