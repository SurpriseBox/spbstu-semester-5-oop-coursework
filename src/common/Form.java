package common;

import java.awt.GridBagConstraints;
import java.awt.Insets;

public final class Form {
    private Form() {
    }

    public static GridBagConstraints place(int x, int y, int width, double weightX) {
        GridBagConstraints constraints = new GridBagConstraints();
        constraints.gridx = x;
        constraints.gridy = y;
        constraints.gridwidth = width;
        constraints.weightx = weightX;
        constraints.fill = GridBagConstraints.HORIZONTAL;
        constraints.insets = new Insets(3, 4, 3, 4);
        constraints.anchor = GridBagConstraints.LINE_START;
        return constraints;
    }
}
