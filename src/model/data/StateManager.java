package model.data;

import java.util.ArrayDeque;
import java.util.Deque;
import tools.jackson.databind.node.ObjectNode;

public class StateManager {
	private final Deque<ObjectNode> undoStack = new ArrayDeque<>();
	private final Deque<ObjectNode> redoStack = new ArrayDeque<>();

	/**
	 * Records the previous state of a new entry change and clears redo history.
	 *
	 * @param before snapshot from before the change
	 */
	void recordChange(ObjectNode before) {
		undoStack.push(before);
		redoStack.clear();
	}

	/**
	 * Looks up the snapshot available for undo without removing it.
	 *
	 * @return the previous snapshot, or {@code null} if the history is empty
	 */
	ObjectNode peekUndo() {
		return undoStack.peek();
	}

	/**
	 * Updates the history after the previous snapshot has been restored.
	 *
	 * @param current state that was active before the undo
	 */
	void completeUndo(ObjectNode current) {
		undoStack.pop();
		redoStack.push(current);
	}

	/**
	 * Looks up the snapshot available for redo without removing it.
	 *
	 * @return the next snapshot, or {@code null} if the history is empty
	 */
	ObjectNode peekRedo() {
		return redoStack.peek();
	}

	/**
	 * Updates the history after the next snapshot has been restored.
	 *
	 * @param current state that was active before the redo
	 */
	void completeRedo(ObjectNode current) {
		redoStack.pop();
		undoStack.push(current);
	}

	/**
	 * Discards the undo and redo history for the current document.
	 */
	void clear() {
		undoStack.clear();
		redoStack.clear();
	}
}
