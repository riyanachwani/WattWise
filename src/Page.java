import javax.swing.JPanel;

/**
 * One screen inside the main WattWise window, such as the meter or the
 * appliance list. The window draws the side rail and header around it.
 */
public abstract class Page extends JPanel {

    protected AppShell shell;

    protected Page() {
        setOpaque(false);
    }

    /** Short name in the side rail, like "Meter". */
    public abstract String navLabel();

    /** Heading shown above the page. */
    public abstract String title();

    /** One line under the heading saying what the page is for. */
    public abstract String subtitle();

    /** Reloads the page's data. Called each time the page is shown. */
    public void refresh() {
    }

    void attach(AppShell shell) {
        this.shell = shell;
    }
}
