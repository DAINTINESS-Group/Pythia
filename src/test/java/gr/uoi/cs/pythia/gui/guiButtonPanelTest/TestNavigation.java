package gr.uoi.cs.pythia.gui.guiButtonPanelTest;

import gr.uoi.cs.pythia.gui.guiButtonPanels.NavigationListener;
import java.awt.Component;

class TestNavigation implements NavigationListener {
    String cardName;

    public void showCard(Component component, String name) { cardName = name; }
    public void showNavigationPanel() {}
    public void setOnShowResultsButton() {}
    public void setOnEditButton() {}
    public void showDataTypeScores() {}
}
