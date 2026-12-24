package dnd.tictactoe.frame;

import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.io.IOException;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JTextField;

import dnd.tictactoe.listener.GameStatusListener;
import dnd.tictactoe.listener.ListenerManager;
import dnd.tictactoe.network.TicTacToeClient;
import dnd.tictactoe.network.TicTacToeServer;

public class InitGameFrame extends JFrame {

	/**
	 * 
	 */
	private static final long serialVersionUID = -3398746780097605604L;

	private boolean needsServerCreation;
	private JTextField addressField;
	private JTextField portField;

	public InitGameFrame() {
		this.setTitle("Start game");
		this.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

		JPanel mainPanel = new JPanel();
		mainPanel.setLayout(new GridBagLayout());
		GridBagConstraints c = new GridBagConstraints();
		c.anchor = GridBagConstraints.CENTER;
		c.insets = new Insets(5, 20, 5, 20);

		c.gridx = 0;
		c.gridy = 0;
		mainPanel.add(createServerCreationPanel(), c);

		c.gridy = 1;
		mainPanel.add(createInformationPanel(), c);

		c.gridy = 2;
		mainPanel.add(createStartButtonPanel(), c);

		this.add(mainPanel);

		this.pack();
		this.setLocationRelativeTo(null);
		this.setVisible(false);
	}

	private JPanel createServerCreationPanel() {
		JPanel serverCreationPanel = new JPanel();
		JCheckBox createServerBox = new JCheckBox();
		JLabel createServerLabel = new JLabel("Create a server");

		createServerBox.addActionListener(e -> {
			needsServerCreation = createServerBox.isSelected();
			addressField.setEnabled(!createServerBox.isSelected());
		});

		serverCreationPanel.setLayout(new BoxLayout(serverCreationPanel, BoxLayout.LINE_AXIS));
		serverCreationPanel.add(createServerBox);
		serverCreationPanel.add(Box.createHorizontalStrut(10));
		serverCreationPanel.add(createServerLabel);

		return serverCreationPanel;
	}

	private JPanel createInformationPanel() {
		JPanel informationPanel = new JPanel();
		addressField = new JTextField(15);
		portField = new JTextField(15);
		JLabel addressLabel = new JLabel("Host");
		JLabel portLabel = new JLabel("Port");

		addressField.setMinimumSize(addressField.getPreferredSize());
		addressField.setText("localhost");
		portField.setMinimumSize(portField.getPreferredSize());
		portField.setText("1234");

		informationPanel.setLayout(new GridBagLayout());
		GridBagConstraints c = new GridBagConstraints();
		c.anchor = GridBagConstraints.CENTER;
		c.insets = new Insets(5, 5, 5, 5);

		c.gridx = 0;
		c.gridy = 0;
		informationPanel.add(addressLabel, c);

		c.gridx = 1;
		informationPanel.add(addressField, c);

		c.gridx = 0;
		c.gridy = 1;
		informationPanel.add(portLabel, c);

		c.gridx = 1;
		informationPanel.add(portField, c);

		return informationPanel;
	}

	private JPanel createStartButtonPanel() {
		JPanel buttonPanel = new JPanel();
		JButton startButton = new JButton("Start game");

		startButton.addActionListener(e -> launchGame());

		buttonPanel.add(startButton);
		return buttonPanel;
	}

	private void launchGame() {
		String address = addressField.getText();
		int port = Integer.valueOf(portField.getText());

		if (needsServerCreation) {
			// Launch server
			try {
				TicTacToeServer server = new TicTacToeServer(port);
				server.launchServer();
			} catch (IOException e) {
				System.err.println("A server already exist on that port, try again!");
				JOptionPane.showMessageDialog(null, "A server already exist on that port, try again!", "Error!",
						JOptionPane.ERROR_MESSAGE);
				return;
			}

			// Launch client on that server (localhost) with the game frame
			try {
				WaitingFrame wframe = new WaitingFrame();
				wframe.initFrame();
				this.dispose();
				
				new GameFrame(null, port);
			} catch (IOException e) {
				System.err.println("Something went wrong when creating the client...");
				JOptionPane.showMessageDialog(null, "Something went wrong when creating the client...", "Error!",
						JOptionPane.ERROR_MESSAGE);
				return;
			}
		} else {
			// Just create the client
			try {
				WaitingFrame wframe = new WaitingFrame();
				wframe.initFrame();
				this.dispose();
				
				new GameFrame(address, port);
			} catch (IOException e) {
				System.err.println("Something went wrong when creating the client...");
				JOptionPane.showMessageDialog(null, "Something went wrong when creating the client...", "Error!",
						JOptionPane.ERROR_MESSAGE);
				return;
			}
		}
	}

	public void initFrame() {
		this.setVisible(true);
	}
	
	private static class WaitingFrame extends JDialog implements GameStatusListener {
		
		/**
		 * 
		 */
		private static final long serialVersionUID = 2452990203962804729L;

		public WaitingFrame() {
			this.setTitle("Waiting...");
			this.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
			ListenerManager.getInstance().registerGameStatusListener(this);
			
			JPanel mainPanel = new JPanel();
			JLabel waitingLabel = new JLabel("Waiting for a worthy opponent...");
			JProgressBar bar = new JProgressBar();
			bar.setIndeterminate(true);
			
			mainPanel.setLayout(new GridBagLayout());
			GridBagConstraints c = new GridBagConstraints();
			c.anchor = GridBagConstraints.CENTER;
			c.insets = new Insets(5, 20, 5, 20);
			
			c.gridx = 0;
			c.gridy = 0;
			mainPanel.add(waitingLabel, c);
			
			c.gridy = 1;
			mainPanel.add(bar, c);
			
			this.add(mainPanel);
			this.pack();
			this.setLocationRelativeTo(null);
			this.setVisible(false);
		}
		
		@Override
		public void onGameStarted(boolean isTurnNow, TicTacToeClient client) {
			this.dispose();
		}
		
		public void initFrame() {
			this.setVisible(true);
		}
	}
}
