package view;

import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GraphicsConfiguration;
import java.awt.Insets;
import java.awt.KeyEventDispatcher;
import java.awt.KeyboardFocusManager;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.Toolkit;
import java.awt.event.KeyEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.net.URL;
import java.util.Arrays;
import javax.imageio.ImageIO;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLayeredPane;
import javax.swing.JWindow;
import javax.swing.Timer;

/** Reveals a photo when the Konami Code is entered in the main window. */
final class KonamiEasterEgg {
	private static final int[] CODE = {
			KeyEvent.VK_UP, KeyEvent.VK_UP, KeyEvent.VK_DOWN, KeyEvent.VK_DOWN,
			KeyEvent.VK_LEFT, KeyEvent.VK_RIGHT, KeyEvent.VK_LEFT, KeyEvent.VK_RIGHT,
			KeyEvent.VK_B, KeyEvent.VK_A
	};
	private static final String PHOTO_RESOURCE = "/view/assets/konami.png";
	private static final long SLIDE_MS = 850;
	private static final long HOLD_MS = 3000;
	private static final int MAX_WIDTH = 240;
	private static final int MAX_HEIGHT = 300;
	private static final int MIN_OUTSIDE_ROOM = 120;

	private final JFrame owner;
	private final int[] recentKeys = new int[CODE.length];
	private Timer animation;

	KonamiEasterEgg(JFrame owner) {
		this.owner = owner;
		KeyboardFocusManager keyboard = KeyboardFocusManager.getCurrentKeyboardFocusManager();
		KeyEventDispatcher dispatcher = this::checkKey;
		WindowAdapter focusListener = new WindowAdapter() {
			@Override
			public void windowGainedFocus(WindowEvent event) {
				keyboard.addKeyEventDispatcher(dispatcher);
			}

			@Override
			public void windowLostFocus(WindowEvent event) {
				keyboard.removeKeyEventDispatcher(dispatcher);
				Arrays.fill(recentKeys, KeyEvent.VK_UNDEFINED);
			}

			@Override
			public void windowClosed(WindowEvent event) {
				windowLostFocus(event);
			}
		};
		owner.addWindowFocusListener(focusListener);
		owner.addWindowListener(focusListener);
	}

	private boolean checkKey(KeyEvent event) {
		if (event.getID() != KeyEvent.KEY_PRESSED) {
			return false;
		}
		System.arraycopy(recentKeys, 1, recentKeys, 0, recentKeys.length - 1);
		recentKeys[recentKeys.length - 1] = event.getModifiersEx() == 0 ? event.getKeyCode() : KeyEvent.VK_UNDEFINED;
		if (Arrays.equals(recentKeys, CODE)) {
			Arrays.fill(recentKeys, KeyEvent.VK_UNDEFINED);
			if (animation == null) {
				showPhoto();
			}
		}
		return false;
	}

	private BufferedImage loadPhoto() {
		try {
			File projectPhoto = new File("src" + PHOTO_RESOURCE);
			if (projectPhoto.isFile()) {
				BufferedImage image = ImageIO.read(projectPhoto);
				if (image != null) {
					return image;
				}
			}
			URL resource = KonamiEasterEgg.class.getResource(PHOTO_RESOURCE);
			if (resource == null) {
				resource = KonamiEasterEgg.class.getResource("/view/assets/konami.jpg");
			}
			if (resource != null) {
				BufferedImage image = ImageIO.read(resource);
				if (image != null) {
					return image;
				}
			}
		} catch (IOException exception) {
			// Keep the animation available with an empty panel.
		}

		BufferedImage emptyPanel = new BufferedImage(MAX_WIDTH, 180, BufferedImage.TYPE_INT_RGB);
		Graphics2D canvas = emptyPanel.createGraphics();
		canvas.setColor(owner.getContentPane().getBackground());
		canvas.fillRect(0, 0, emptyPanel.getWidth(), emptyPanel.getHeight());
		canvas.setColor(owner.getContentPane().getForeground());
		canvas.drawRect(0, 0, emptyPanel.getWidth() - 1, emptyPanel.getHeight() - 1);
		canvas.dispose();
		return emptyPanel;
	}

	private void showPhoto() {
		BufferedImage image = loadPhoto();
		Rectangle windowBounds = owner.getBounds();
		GraphicsConfiguration screen = owner.getGraphicsConfiguration();
		Rectangle screenBounds = screen.getBounds();
		Insets insets = Toolkit.getDefaultToolkit().getScreenInsets(screen);
		int leftRoom = windowBounds.x - screenBounds.x - insets.left;
		int rightRoom = screenBounds.x + screenBounds.width - insets.right - windowBounds.x - windowBounds.width;
		boolean onRight = rightRoom >= leftRoom;
		int outsideRoom = Math.max(leftRoom, rightRoom);
		boolean outside = outsideRoom >= MIN_OUTSIDE_ROOM;
		JLayeredPane layers = owner.getLayeredPane();
		int top = screenBounds.y + insets.top;
		int bottom = screenBounds.y + screenBounds.height - insets.bottom;
		int visibleTop = Math.max(windowBounds.y, top);
		int visibleBottom = Math.min(windowBounds.y + windowBounds.height, bottom);
		int availableWidth = outside ? outsideRoom : layers.getWidth();
		int availableHeight = outside ? visibleBottom - visibleTop : layers.getHeight();
		if (availableWidth <= 0 || availableHeight <= 0) {
			return;
		}
		double scale = Math.min(Math.min(MAX_WIDTH, availableWidth) / (double) image.getWidth(),
				Math.min(MAX_HEIGHT, availableHeight) / (double) image.getHeight());
		Dimension size = new Dimension(Math.max(1, (int) (image.getWidth() * scale)),
				Math.max(1, (int) (image.getHeight() * scale)));
		boolean slidesRight = outside && onRight;
		JComponent photo = new JComponent() {
			@Override
			protected void paintComponent(Graphics graphics) {
				Graphics2D canvas = (Graphics2D) graphics.create();
				canvas.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
				int x = slidesRight ? getWidth() - size.width : 0;
				canvas.drawImage(image, x, 0, size.width, size.height, null);
				canvas.dispose();
			}

			@Override
			public boolean contains(int x, int y) {
				return false;
			}
		};

		JWindow popup = outside ? new JWindow(owner) : null;
		if (outside) {
			popup.setFocusableWindowState(false);
			popup.setAutoRequestFocus(false);
			popup.setContentPane(photo);
		} else {
			layers.add(photo, JLayeredPane.PALETTE_LAYER);
		}

		long started = System.nanoTime();
		animation = new Timer(16, event -> {
			double elapsed = (System.nanoTime() - started) / 1_000_000.0;
			if (!owner.isShowing() || (owner.getExtendedState() & JFrame.ICONIFIED) != 0
					|| !owner.getBounds().equals(windowBounds) || elapsed >= 2 * SLIDE_MS + HOLD_MS) {
				animation.stop();
				animation = null;
				if (outside) {
					popup.dispose();
				} else {
					Rectangle exposed = photo.getBounds();
					layers.remove(photo);
					layers.repaint(exposed);
				}
				return;
			}

			double progress = Math.min(1.0, Math.min(elapsed, 2 * SLIDE_MS + HOLD_MS - elapsed) / SLIDE_MS);
			double eased = progress * progress * (3 - 2 * progress);
			int width = Math.max(1, (int) Math.round(size.width * eased));
			if (outside) {
				int x = onRight ? windowBounds.x + windowBounds.width : windowBounds.x - width;
				int y = visibleTop + (availableHeight - size.height) / 2;
				popup.setBounds(x, y, width, size.height);
				if (!popup.isVisible()) {
					popup.setVisible(true);
				}
			} else {
				photo.setBounds(layers.getWidth() - width, (availableHeight - size.height) / 2, width, size.height);
			}
			photo.repaint();
		});
		animation.start();
	}
}
