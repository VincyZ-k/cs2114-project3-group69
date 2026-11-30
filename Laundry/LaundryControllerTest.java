
package Laundry;

import java.awt.Color;
import java.lang.reflect.Field;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JRadioButton;
import javax.swing.JTextField;
import javax.swing.JPanel;
import javax.swing.DefaultListModel;
import javax.swing.SwingUtilities;
import student.TestCase;

/**
 * Tests the LaundryController with a real model and view.
 * Includes automatic and manual drying.
 *
 * @version 2026.11.30
 */
public class LaundryControllerTest extends TestCase
{
    private LaundryModel model;
    private LaundryView view;
    private LaundryController controller;
    private boolean automaticDrying;

    /**
     * Creates a fresh model, view, and controller.
     */
    @Override
    public void setUp()
    {
        automaticDrying = false;

        onEDT(() -> {
            model = new LaundryModel();

            view = new LaundryView()
            {
                @Override
                public boolean isAutomaticDryingSelected()
                {
                    return automaticDrying;
                }
            };

            controller = new LaundryController(model, view);
        });
    }


    /**
     * Closes the window after each test.
     */
    @Override
    public void tearDown()
    {
        onEDT(() -> view.dispose());
    }


    /**
     * Tests the initial state.
     */
    public void testInitialState()
    {
        assertEquals(8, model.getMachines().size());
        assertEquals(8, machineRows());
        assertFalse(dryerButton().isEnabled());

        for (MachineType type : MachineType.values())
        {
            assertEquals(0, displayedQueue(type).getSize());
        }
    }


    /**
     * Tests assigning visitors to available machines.
     */
    public void testJoinAvailableMachines()
    {
        int n = 0;

        for (MachineType type : MachineType.values())
        {
            String name = "Visitor" + n++;

            controller.handleJoin(name, type);

            assertTrue(message().contains(
                name + " assigned to machine "));
            assertEquals(0, model.getQueueSize(type));
        }
    }


    /**
     * Tests queues when all machines are occupied.
     */
    public void testJoinQueues()
    {
        for (MachineType type : MachineType.values())
        {
            int capacity = type == MachineType.DRYER ? 4 : 2;

            for (int i = 0; i < capacity; i++)
            {
                controller.handleJoin("Using" + i, type);
            }

            controller.handleJoin("Waiting", type);

            assertTrue(message().contains("Waiting added to queue"));
            assertEquals(1, model.getQueueSize(type));
            assertEquals("1. Waiting",
                displayedQueue(type).get(0));
        }
    }


    /**
     * Tests invalid registration inputs.
     */
    public void testJoinInvalidInputs()
    {
        controller.handleJoin("", MachineType.LARGE_WASHER);
        assertTrue(errorIsRed());

        controller.handleJoin("Alex", null);
        assertTrue(errorIsRed());

        assertTrue(model.getMachine(1).isAvailable());
    }


    /**
     * Tests registration with automatic drying disabled.
     */
    public void testJoinManualDrying()
    {
        automaticDrying = false;

        controller.handleJoin("Alex", MachineType.LARGE_WASHER);

        assertEquals("Alex",
            model.getMachine(1).getCurrentVisitor().getName());

        controller.handleFinish(1);

        assertTrue(message().contains("Send to dryer"));
        assertTrue(dryerButton().isEnabled());
    }


    /**
     * Tests registration with automatic drying enabled.
     */
    public void testJoinAutomaticDrying()
    {
        automaticDrying = true;

        controller.handleJoin("Alex", MachineType.LARGE_WASHER);

        assertEquals("Alex",
            model.getMachine(1).getCurrentVisitor().getName());

        controller.handleFinish(1);

        assertTrue(message().contains(
            "Automatically transferred to dryer service"));
        assertFalse(dryerButton().isEnabled());
    }


    /**
     * Tests automatic drying when dryers are full.
     */
    public void testAutomaticDryingQueue()
    {
        automaticDrying = false;

        for (int i = 0; i < 4; i++)
        {
            controller.handleJoin("Drying" + i, MachineType.DRYER);
        }

        automaticDrying = true;

        controller.handleJoin("Alex", MachineType.SMALL_WASHER);
        controller.handleFinish(3);

        assertTrue(message().contains(
            "Automatically transferred"));
        assertEquals(1, model.getQueueSize(MachineType.DRYER));
        assertEquals("1. Alex",
            displayedQueue(MachineType.DRYER).get(0));
        assertFalse(dryerButton().isEnabled());
    }


    /**
     * Tests finishing a washer without a waiting visitor.
     */
    public void testFinishWasherNoNext()
    {
        controller.handleJoin("Alex", MachineType.LARGE_WASHER);
        controller.handleFinish(1);

        assertTrue(message().contains(
            "Alex finished on machine 1"));
        assertTrue(message().contains("Send to dryer"));
        assertTrue(model.getMachine(1).isAvailable());
        assertTrue(dryerButton().isEnabled());
    }


    /**
     * Tests finishing a washer with another visitor waiting.
     */
    public void testFinishWasherWithNext()
    {
        controller.handleJoin("A", MachineType.SMALL_WASHER);
        controller.handleJoin("B", MachineType.SMALL_WASHER);
        controller.handleJoin("C", MachineType.SMALL_WASHER);

        controller.handleFinish(3);

        assertTrue(message().contains("Next served: C"));
        assertEquals("C",
            model.getMachine(3).getCurrentVisitor().getName());
        assertEquals(0,
            displayedQueue(MachineType.SMALL_WASHER).getSize());
        assertTrue(dryerButton().isEnabled());
    }


    /**
     * Tests finishing a dryer without a waiting visitor.
     */
    public void testFinishDryerNoNext()
    {
        controller.handleJoin("Alex", MachineType.DRYER);
        controller.handleFinish(5);

        assertEquals("Alex finished on machine 5", message());
        assertTrue(model.getMachine(5).isAvailable());
        assertFalse(dryerButton().isEnabled());
    }


    /**
     * Tests finishing a dryer with someone waiting.
     */
    public void testFinishDryerWithNext()
    {
        for (int i = 0; i < 4; i++)
        {
            controller.handleJoin("D" + i, MachineType.DRYER);
        }

        controller.handleJoin("Next", MachineType.DRYER);
        controller.handleFinish(5);

        assertTrue(message().contains("Next served: Next"));
        assertEquals("Next",
            model.getMachine(5).getCurrentVisitor().getName());
        assertFalse(dryerButton().isEnabled());
    }


    /**
     * Tests finishing invalid or available machines.
     */
    public void testFinishErrors()
    {
        controller.handleFinish(99);
        assertTrue(errorIsRed());

        controller.handleFinish(1);
        assertEquals("Machine already free", message());
        assertTrue(errorIsRed());
    }


    /**
     * Tests registering through the view button.
     */
    public void testRegisterButton()
    {
        onEDT(() -> {
            nameField().setText(" Alex ");
            radio("largeBtn").setSelected(true);
            button("registerButton").doClick();
        });

        assertEquals("Alex",
            model.getMachine(1).getCurrentVisitor().getName());
        assertEquals("", nameField().getText());
        assertNull(view.getSelectedType());
    }


    /**
     * Tests invalid registration through the button.
     */
    public void testInvalidRegisterButton()
    {
        onEDT(() -> {
            nameField().setText("Alex");
            button("registerButton").doClick();
        });

        assertEquals("Alex", nameField().getText());
        assertTrue(errorIsRed());

        onEDT(() -> {
            radio("smallBtn").setSelected(true);
            nameField().setText(" ");
            button("registerButton").doClick();
        });

        assertEquals(" ", nameField().getText());
        assertTrue(errorIsRed());
    }


    /**
     * Tests the finish button listener.
     */
    public void testFinishButton()
    {
        controller.handleJoin("Alex", MachineType.LARGE_WASHER);

        onEDT(() -> machineFinishButton(0).doClick());

        assertTrue(model.getMachine(1).isAvailable());
        assertTrue(dryerButton().isEnabled());
    }


    /**
     * Tests manually sending a visitor to a free dryer.
     */
    public void testSendToAvailableDryer()
    {
        automaticDrying = false;

        controller.handleJoin("Alex", MachineType.LARGE_WASHER);
        controller.handleFinish(1);

        onEDT(() -> dryerButton().doClick());

        assertEquals("Alex assigned to dryer 5", message());
        assertEquals("Alex",
            model.getMachine(5).getCurrentVisitor().getName());
        assertFalse(dryerButton().isEnabled());
    }


    /**
     * Tests manually sending a visitor to a full dryer group.
     */
    public void testSendToFullDryers()
    {
        automaticDrying = false;

        for (int i = 0; i < 4; i++)
        {
            controller.handleJoin("Drying" + i, MachineType.DRYER);
        }

        controller.handleJoin("Alex", MachineType.SMALL_WASHER);
        controller.handleFinish(3);

        onEDT(() -> dryerButton().doClick());

        assertEquals("Alex added to dryer queue", message());
        assertEquals("Alex",
            model.getWaitingList(MachineType.DRYER)
                .get(0).getName());
        assertEquals("1. Alex",
            displayedQueue(MachineType.DRYER).get(0));
        assertFalse(dryerButton().isEnabled());
    }


    /**
     * Tests invalid dryer transfers.
     */
    public void testSendToDryerError()
    {
        controller.handleSendToDryer(null);

        assertTrue(errorIsRed());
        assertFalse(dryerButton().isEnabled());
    }


    /**
     * Tests that the latest finished washer is transferred.
     */
    public void testLastFinishedWasher()
    {
        automaticDrying = false;

        controller.handleJoin("First", MachineType.LARGE_WASHER);
        controller.handleJoin("Second", MachineType.SMALL_WASHER);

        controller.handleFinish(1);
        controller.handleFinish(3);

        onEDT(() -> dryerButton().doClick());

        assertEquals("Second",
            model.getMachine(5).getCurrentVisitor().getName());
        assertFalse(dryerButton().isEnabled());
    }


    /**
     * Tests registering another visitor after finishing.
     */
    public void testRefreshAfterFinish()
    {
        controller.handleJoin("Alex", MachineType.LARGE_WASHER);
        controller.handleFinish(1);

        controller.handleJoin("Bob", MachineType.LARGE_WASHER);

        assertEquals("Bob",
            model.getMachine(1).getCurrentVisitor().getName());
        assertEquals(8, machineRows());
    }


    // ---------- Helper methods ----------

    private String message()
    {
        return field("messageLabel", JLabel.class).getText();
    }


    private boolean errorIsRed()
    {
        return Color.RED.equals(
            field("messageLabel", JLabel.class).getForeground());
    }


    private JTextField nameField()
    {
        return field("nameField", JTextField.class);
    }


    private JRadioButton radio(String name)
    {
        return field(name, JRadioButton.class);
    }


    private JButton button(String name)
    {
        return field(name, JButton.class);
    }


    private JButton dryerButton()
    {
        return button("sendToDryerButton");
    }


    private int machineRows()
    {
        return field("machinePanel", JPanel.class)
            .getComponentCount();
    }


    private JButton machineFinishButton(int row)
    {
        JPanel panel = field("machinePanel", JPanel.class);
        JPanel machineRow = (JPanel)panel.getComponent(row);

        return (JButton)machineRow.getComponent(1);
    }


    @SuppressWarnings("unchecked")
    private DefaultListModel<String> displayedQueue(MachineType type)
    {
        String name = type == MachineType.LARGE_WASHER
            ? "largeListModel"
            : type == MachineType.SMALL_WASHER
                ? "smallListModel" : "dryerListModel";

        return field(name, DefaultListModel.class);
    }


    private <T> T field(String name, Class<T> type)
    {
        try
        {
            Field f = LaundryView.class.getDeclaredField(name);
            f.setAccessible(true);
            return type.cast(f.get(view));
        }
        catch (ReflectiveOperationException e)
        {
            throw new AssertionError(e);
        }
    }


    private void onEDT(Runnable action)
    {
        try
        {
            if (SwingUtilities.isEventDispatchThread())
            {
                action.run();
            }
            else
            {
                SwingUtilities.invokeAndWait(action);
            }
        }
        catch (Exception e)
        {
            throw new AssertionError(e);
        }
    }
}
