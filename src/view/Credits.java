package view;

import java.util.function.Consumer;

import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.JTextPane;
import javax.swing.SwingConstants;
import javax.swing.text.SimpleAttributeSet;
import javax.swing.text.Style;
import javax.swing.text.StyleConstants;
import javax.swing.text.StyledDocument;

public class Credits extends JDialog {
	
	public Credits(JFrame parent) {
		super(parent, "Credits", true);
        setSize(400, 300);
        setLocationRelativeTo(null);
        
        JTextPane pane = new JTextPane();
        pane.setEditable(false);
        pane.setFocusable(false);

        StyledDocument doc = pane.getStyledDocument();

        Style normal = pane.addStyle("normal", null);
        StyleConstants.setFontSize(normal, 16);

        Style fett = pane.addStyle("fett", null);
        StyleConstants.setBold(fett, true);
        StyleConstants.setFontSize(fett, 16);
        
        SimpleAttributeSet center = new SimpleAttributeSet();
        StyleConstants.setAlignment(center, StyleConstants.ALIGN_CENTER);

        try {
        	doc.setParagraphAttributes(0, doc.getLength(), center, false);
		    doc.insertString(doc.getLength(), "Credits\n\n", fett);
		    doc.insertString(doc.getLength(), "GUI - Design - Data - Management - Logik \n\n", normal);
		    doc.insertString(doc.getLength(), "S3-R4\n", normal);
		    doc.insertString(doc.getLength(), "FaelXavo\n", normal);
		    doc.insertString(doc.getLength(), "Tom Neumann\n", normal);
		    doc.insertString(doc.getLength(), "Max Neumann\n", normal);
		    doc.insertString(doc.getLength(), "Barbod Rhabar\n", normal);
		    doc.insertString(doc.getLength(), "https://github.com/S3-R4/Literaturverzeichnis", normal);
        } catch (Exception e) {
        	System.out.print(e);
        }
        
        add(pane);
    }
}
