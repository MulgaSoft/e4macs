/**
 * Copyright (c) 2026 Mark Feber, MulgaSoft
 *
 * All rights reserved. This program and the accompanying materials
 * are made available under the terms of the Eclipse Public License v1.0
 * which accompanies this distribution, and is available at
 * http://www.eclipse.org/legal/epl-v10.html
 */
package com.mulgasoft.emacsplus.commands;

import static com.mulgasoft.emacsplus.IEmacsPlusCommandDefinitionIds.BACK_TO_INDENT;

import org.eclipse.core.commands.ExecutionEvent;
import org.eclipse.core.commands.common.CommandException;
import org.eclipse.jface.text.BadLocationException;
import org.eclipse.jface.text.IDocument;
import org.eclipse.jface.text.ITextSelection;
import org.eclipse.jface.text.TextSelection;
import org.eclipse.ui.texteditor.ITextEditor;

import com.mulgasoft.emacsplus.EmacsPlusActivation;

/**
 * comment-line
 * 
 * Comment or uncomment current line and leave point after it.
 * With positive prefix, apply to N lines including current one.
 * With negative prefix, apply to -N lines above.
 * 
 *   
 * Also, further consecutive invocations of this command will inherit 
 * the negative argument.
 */
public class LineCommentHandler extends CommentHandler {

	private final static String TOGGLE_COMMENT = "org.eclipse.tm4e.languageconfiguration.toggleLineCommentCommand"; //$NON-NLS-1$ 
	
	@Override
	protected int transform(ITextEditor editor, IDocument document, ITextSelection currentSelection,
			ExecutionEvent event) throws BadLocationException {
		boolean notRegion = currentSelection.getLength() == 0; 
		int dir = (getUniversalCount() < 0) ? -1 : 1; 
		ITextSelection newSelection = currentSelection;
		int startLine = newSelection.getStartLine();
		if (notRegion && dir < 0) {
			// move up first
			newSelection = setSelection(editor, gotoNextLine(document, currentSelection, dir));
		}
		// Use the generic line comment
		tm4eLineComment(editor, newSelection);
		if (notRegion) {
			if (dir > 0) {
				// move down after
				newSelection = setSelection(editor, gotoNextLine(document, currentSelection, dir));
			} 
			// As Eclipse moves the offset when characters are added/deleted by the 
			// line comment command, check if the new offset is on the wrong line
			int newLine = newSelection.getStartLine();
			// If we've moved one line too many, adjust the selection
			if (Math.abs(newLine - startLine) > Math.abs(dir)) {
    			int newOffset = document.getLineOffset(newLine - dir);
    			newSelection = new TextSelection(document,newOffset,0);
			}
			// This ensures we're on the right selection for edge cases and when dir is negative
			setSelection(editor,newSelection);
			// emacs only does this when not using a region
			try { executeCommand(BACK_TO_INDENT, null); } catch (CommandException e) { /* Ignore */ }
		}
		return getCursorOffset(editor);
	}

	/**
	 * Call the TextMate version of line comment, and leave the point wherever it leaves it
	 *  
	 * @param editor
	 * @param currentSelection - command caller has set this already 
	 * @return the offset No-op
	 */
	protected int tm4eLineComment(ITextEditor editor, ITextSelection currentSelection) {
		try {
			// check if Tm4e has been loaded
			if (EmacsPlusActivation.getInstance().hasTm4e() ) {
				executeCommand(TOGGLE_COMMENT, null);
			}
		} catch (CommandException e) {
			// Ignore, command must not be supported or tm4e not loaded
		}
		return NO_OFFSET;
	}	

	
}
