package p1.journal;

import javax.inject.Inject;
import javax.swing.SwingUtilities;
import net.runelite.api.Client;
import net.runelite.api.GameState;
import net.runelite.api.ItemContainer;
import net.runelite.api.Player;
import net.runelite.api.Quest;
import net.runelite.api.QuestState;
import net.runelite.api.events.GameStateChanged;
import net.runelite.api.events.GameTick;
import net.runelite.api.gameval.InventoryID;
import net.runelite.api.gameval.ItemID;
import net.runelite.api.gameval.VarPlayerID;
import net.runelite.client.eventbus.Subscribe;
import net.runelite.client.plugins.Plugin;
import net.runelite.client.plugins.PluginDescriptor;
import net.runelite.client.ui.ClientToolbar;
import net.runelite.client.ui.NavigationButton;

@PluginDescriptor(
    name = "P1 Field Journal",
    description = "Track one quest and observe the opening Rune Mysteries milestone",
    enabledByDefault = false
)
public final class JournalPlugin extends Plugin
{
    @Inject private Client client;
    @Inject private ClientToolbar toolbar;

    private JournalPanel panel;
    private NavigationButton button;
    private Journal journal;
    private Quest selected;
    private Player player;
    private int failures;
    private long revision;
    private String lastText;

    @Override
    protected void startUp() throws Exception
    {
        Runnable create = () -> panel = new JournalPanel(this::select);
        if (SwingUtilities.isEventDispatchThread())
        {
            create.run();
        }
        else
        {
            SwingUtilities.invokeAndWait(create);
        }
        button = NavigationButton.builder()
            .tooltip("P1 Field Journal")
            .icon(JournalPanel.crest(20, 20))
            .panel(panel)
            .priority(6)
            .build();
        toolbar.addNavigation(button);
    }

    @Override
    protected void shutDown()
    {
        synchronized (this)
        {
            clear();
            panel = null;
        }
        if (button != null)
        {
            toolbar.removeNavigation(button);
            button = null;
        }
    }

    private void clear()
    {
        revision++;
        journal = null;
        selected = null;
        player = null;
        lastText = null;
        failures = 0;
    }

    private synchronized void select(Quest quest)
    {
        clear();
        if (panel != null && quest != null)
        {
            selected = quest;
            journal = new Journal();
        }
    }

    // Reject queued updates after pausing, switching quests or changing worlds.
    private void show(String text)
    {
        if (panel == null || text.equals(lastText))
        {
            return;
        }
        lastText = text;
        long expected = ++revision;
        SwingUtilities.invokeLater(() -> render(expected, text));
    }

    private synchronized void render(long expected, String text)
    {
        if (panel != null && expected == revision)
        {
            panel.display(text, journal != null && !journal.stopped());
        }
    }

    @Subscribe
    public synchronized void onGameStateChanged(GameStateChanged event)
    {
        if (event.getGameState() != GameState.LOGGED_IN && journal != null)
        {
            clear();
            show("Session interrupted. Select Track when back in a world.");
        }
    }

    @Subscribe
    public synchronized void onGameTick(GameTick event)
    {
        if (journal == null || !client.isClientThread())
        {
            return;
        }
        Player current = client.getLocalPlayer();
        if (client.getGameState() != GameState.LOGGED_IN || current == null
            || (player != null && current != player))
        {
            clear();
            show("Player session changed. Select Track to start again.");
            return;
        }
        // Retain only the final note until the session changes.
        if (journal.stopped())
        {
            return;
        }
        player = current;
        try
        {
            QuestState state = selected.getState(client);
            boolean rune = selected == Quest.RUNE_MYSTERIES;
            int stage = 0;
            int count = 0;
            if (rune)
            {
                ItemContainer inventory = client.getItemContainer(InventoryID.INV);
                if (inventory == null)
                {
                    unavailable();
                    return;
                }
                stage = client.getVarpValue(VarPlayerID.RUNEMYSTERIES);
                count = inventory.count(ItemID.AIR_TALISMAN);
            }
            failures = 0;
            show(journal.observe(state, rune, stage, count));
        }
        catch (RuntimeException ex)
        {
            unavailable();
        }
    }

    private void unavailable()
    {
        if (++failures >= 3)
        {
            clear();
            show("Readings unavailable. Tracking stopped. Select Track to retry.");
            return;
        }
        journal = new Journal();
        show("Waiting for fresh game data…");
    }
}
