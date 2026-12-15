package view;

import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JRootPane;

/** Configures keyboard shortcuts for Swing views. */
final class KeyboardShortcuts {
	private KeyboardShortcuts() {
	}

	/** Makes Enter activate the form's confirmation button while the form is open. */
	static void setConfirmOnEnter(JComponent form, JButton button, boolean active) {
		JRootPane root = form.getRootPane();
		if (root == null) {
			return;
		}
		if (active) {
			root.setDefaultButton(button);
		} else if (root.getDefaultButton() == button) {
			root.setDefaultButton(null);
		}
	}
	
	
}
