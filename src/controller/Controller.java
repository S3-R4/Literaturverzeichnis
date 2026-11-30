package controller;

import java.awt.Toolkit;
import java.awt.datatransfer.StringSelection;
import java.util.List;

public class Controller {
	public void copyToClipboard(String text) {
		StringSelection selection = new StringSelection(text);
		Toolkit.getDefaultToolkit().getSystemClipboard().setContents(selection, null);
		
	}

    public void copyToClipboard(List<String> list) {
        StringBuilder sb = new StringBuilder();
        
        for(String s : list) {
            sb.append(s + "\n");
        }

        copyToClipboard(sb.toString());
    }
	
}
