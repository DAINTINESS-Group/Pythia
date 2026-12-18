package gr.uoi.cs.pythia.gui.guiButtonPanels;

import java.awt.Component;

public interface NavigationListener {
    void showCard(Component component, String cardName);
    void showDataTypeScores();
    void showNavigationPanel();
    void setOnShowResultsButton();
    void setOnEditButton();
}
