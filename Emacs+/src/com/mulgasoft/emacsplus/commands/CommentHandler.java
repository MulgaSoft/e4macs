/**
 * Copyright (c) 2026 Mark Feber, MulgaSoft
 *
 * All rights reserved. This program and the accompanying materials
 * are made available under the terms of the Eclipse Public License v1.0
 * which accompanies this distribution, and is available at
 * http://www.eclipse.org/legal/epl-v10.html
 */
package com.mulgasoft.emacsplus.commands;

import org.eclipse.jface.text.BadLocationException;
import org.eclipse.jface.text.IDocument;
import org.eclipse.jface.text.IRegion;
import org.eclipse.jface.text.ITextSelection;
import org.eclipse.jface.text.TextSelection;

/**
 * Base class for commenting
 * 
 * @author Mark Feber - initial API and implementation 
 */
public abstract class CommentHandler extends EmacsPlusCmdHandler {

	/**
	 * Move up or down one line
	 * 
	 * @param document
	 * @param currentSelection
	 * @param dir - number of lines to move, typically 1 or -1
	 * @return a zero length TextSelection on the "next" line
	 * 
	 * @throws BadLocationException when moving outside the documents area
	 */
	protected ITextSelection gotoNextLine(IDocument document, ITextSelection currentSelection, int dir) 
			throws BadLocationException {
		int currentLine = currentSelection.getStartLine();
		currentLine = currentLine + dir;
		if (currentLine < 0 || ((dir >= 0) && currentLine > document.getNumberOfLines())) {
			throw new BadLocationException();
		}
		IRegion reg = document.getLineInformation(currentLine);
		TextSelection sel = new TextSelection(document, reg.getOffset(), 0);
		sel.getStartLine();
		return sel;
	}
}
