
package Laundry;

import java.awt.Color;
import java.lang.reflect.Field;
import java.util.Collections;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.DefaultListModel;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import student.TestCase;

/**
 * Tests LaundryView, including automatic drying.
 *
 * @version 2026.11.30
 */
public class LaundryViewTest extends TestCase
{
    private LaundryView view;
    private LaundryModel model;

    /**
     * Creates a fresh view and model.
     */
    @Override
    public void setUp()
    {
        onEDT(() -> {
            view = new LaundryView();
            model = new LaundryModel();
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
     * Tests the initial interface state.
     */
    public void testInitialState()
    {
        assertNull(view.getSelectedType());
        assertEquals("", nameField().getText());
        assertFalse(dryerButton().isEnabled());
        assertFalse(automaticBox().isEnabled());
        assertFalse(view.isAutomaticDryingSelected());
    }


    /**
     * Tests selecting each machine type.
     */
    public void testAllSelections()
    {
        assertNull(view.getSelectedType());

        onEDT(() -> radio("largeBtn").doClick());
        assertEquals(MachineType.LARGE_WASHER,
            view.getSelectedType());

        onEDT(() -> radio("smallBtn").doClick());
        assertEquals(MachineType.SMALL_WASHER,
            view.getSelectedType());

        onEDT(() -> radio("dryerBtn").doClick());
        assertEquals(MachineType.DRYER,
            view.getSelectedType());
    }


    /**
     * Tests that large washers allow automatic drying.
     */
    public void testLargeWasherAutomaticDrying()
    {
        onEDT(() -> radio("largeBtn").doClick());

        assertTrue(automaticBox().isEnabled());
        assertFalse(view.isAutomaticDryingSelected());

        onEDT(() -> automaticBox().doClick());

        assertTrue(view.isAutomaticDryingSelected());
    }


    /**
     * Tests that small washers allow automatic drying.
     */
    public void testSmallWasherAutomaticDrying()
    {
        onEDT(() -> radio("smallBtn").doClick());

        assertTrue(automaticBox().isEnabled());

        onEDT(() -> automaticBox().doClick());

        assertTrue(view.isAutomaticDryingSelected());
    }


    /**
     * Tests turning automatic drying off.
     */
    public void testAutomaticDryingToggle()
    {
        onEDT(() -> {
            radio("largeBtn").doClick();
            automaticBox().doClick();
        });

        assertTrue(view.isAutomaticDryingSelected());

        onEDT(() -> automaticBox().doClick());

        assertFalse(view.isAutomaticDryingSelected());
        assertTrue(automaticBox().isEnabled());
    }


    /**
     * Tests that dryers cannot select automatic drying.
     */
    public void testDryerDisablesAutomaticDrying()
    {
        onEDT(() -> radio("dryerBtn").doClick());

        assertFalse(automaticBox().isEnabled());
        assertFalse(view.isAutomaticDryingSelected());
    }


    /**
     * Tests that switching from washer to dryer
     * clears the automatic drying selection.
     */
    public void testSwitchWasherToDryer()
    {
        onEDT(() -> {
            radio("largeBtn").doClick();
            automaticBox().doClick();
        });

        assertTrue(view.isAutomaticDryingSelected());

        onEDT(() -> radio("dryerBtn").doClick());

        assertFalse(view.isAutomaticDryingSelected());
        assertFalse(automaticBox().isEnabled());
        assertEquals(MachineType.DRYER,
            view.getSelectedType());
    }


    /**
     * Tests switching from dryer back to washer.
     */
    public void testSwitchDryerToWasher()
    {
        onEDT(() -> {
            radio("dryerBtn").doClick();
            radio("smallBtn").doClick();
        });

        assertTrue(automaticBox().isEnabled());
        assertFalse(view.isAutomaticDryingSelected());
    }


    /**
     * Tests clearing all registration inputs.
     */
    public void testClearInput()
    {
        onEDT(() -> {
            nameField().setText("Alex");
            radio("largeBtn").doClick();
            automaticBox().doClick();

            view.clearInput();
        });

        assertEquals("", nameField().getText());
        assertNull(view.getSelectedType());
        assertFalse(view.isAutomaticDryingSelected());
        assertFalse(automaticBox().isEnabled());
    }


    /**
     * Tests the registration listener.
     */
    public void testRegisterListener()
    {
        AtomicReference<String> receivedName =
            new AtomicReference<>();

        AtomicReference<MachineType> receivedType =
            new AtomicReference<>();

        onEDT(() -> {
            view.setJoinListener((name, type) -> {
                receivedName.set(name);
                receivedType.set(type);
            });

            nameField().setText("Alex");
            radio("largeBtn").doClick();
            button("registerButton").doClick();
        });

        assertEquals("Alex", receivedName.get());
        assertEquals(MachineType.LARGE_WASHER,
            receivedType.get());
    }


    /**
     * Tests registration with automatic drying selected.
     */
    public void testRegisterWithAutomaticDrying()
    {
        AtomicReference<MachineType> receivedType =
            new AtomicReference<>();

        onEDT(() -> {
            view.setJoinListener((name, type) ->
                receivedType.set(type));

            nameField().setText("Alex");
            radio("smallBtn").doClick();
            automaticBox().doClick();
            button("registerButton").doClick();
        });

        assertEquals(MachineType.SMALL_WASHER,
            receivedType.get());
        assertTrue(view.isAutomaticDryingSelected());
    }


    /**
     * Tests registration without selecting equipment.
     */
    public void testRegisterWithoutSelectedType()
    {
        AtomicReference<MachineType> type =
            new AtomicReference<>(MachineType.DRYER);

        onEDT(() -> {
            view.setJoinListener((name, selected) ->
                type.set(selected));

            button("registerButton").doClick();
        });

        assertNull(type.get());
    }


    /**
     * Tests registration without a listener.
     */
    public void testRegisterWithoutListener()
    {
        onEDT(() -> {
            view.setJoinListener(null);
            nameField().setText("Alex");
            button("registerButton").doClick();
        });

        assertEquals("Alex", nameField().getText());
    }


    /**
     * Tests normal and error messages.
     */
    public void testMessages()
    {
        onEDT(() -> view.showError("Bad name"));

        assertEquals("Bad name", message().getText());
        assertEquals(Color.RED, message().getForeground());

        onEDT(() -> view.showMessage("Registered"));

        assertEquals("Registered", message().getText());
        assertEquals(Color.DARK_GRAY,
            message().getForeground());
    }


    /**
     * Tests the disabled dryer button.
     */
    public void testDisabledDryerButton()
    {
        AtomicInteger calls = new AtomicInteger();

        onEDT(() -> {
            view.setDryerListener(calls::incrementAndGet);
            view.setDryerButtonEnabled(false);
            dryerButton().doClick();
        });

        assertEquals(0, calls.get());
    }


    /**
     * Tests the enabled dryer button.
     */
    public void testEnabledDryerButton()
    {
        AtomicInteger calls = new AtomicInteger();

        onEDT(() -> {
            view.setDryerListener(calls::incrementAndGet);
            view.setDryerButtonEnabled(true);
            dryerButton().doClick();
        });

        assertEquals(1, calls.get());

        onEDT(() -> view.setDryerButtonEnabled(false));
        assertFalse(dryerButton().isEnabled());
    }


    /**
     * Tests the dryer button without a listener.
     */
    public void testDryerWithoutListener()
    {
        onEDT(() -> {
            view.setDryerListener(null);
            view.setDryerButtonEnabled(true);
            dryerButton().doClick();
        });

        assertTrue(dryerButton().isEnabled());
    }


    /**
     * Tests displaying available machines.
     */
    public void testAvailableMachines()
    {
        onEDT(() -> view.showMachines(model.getMachines()));

        assertEquals(8, machines().getComponentCount());

        for (int i = 0; i < 8; i++)
        {
            assertTrue(machineLabel(i).getText()
                .contains("Available"));

            assertEquals(new Color(0, 120, 0),
                machineLabel(i).getForeground());

            assertFalse(finishButton(i).isEnabled());
        }

        assertTrue(machineLabel(0).getText()
            .contains("Large Washer"));

        assertTrue(machineLabel(2).getText()
            .contains("Small Washer"));

        assertTrue(machineLabel(4).getText()
            .contains("Dryer"));
    }


    /**
     * Tests displaying an occupied machine.
     */
    public void testOccupiedMachine()
    {
        model.requestMachine("Alex", MachineType.LARGE_WASHER,
            false);

        onEDT(() -> view.showMachines(model.getMachines()));

        assertTrue(machineLabel(0).getText()
            .contains("In use by Alex"));

        assertEquals(new Color(170, 0, 0),
            machineLabel(0).getForeground());

        assertTrue(finishButton(0).isEnabled());
    }


    /**
     * Tests forwarding the machine ID when finish is clicked.
     */
    public void testFinishListener()
    {
        model.requestMachine("Alex", MachineType.LARGE_WASHER,
            false);

        AtomicInteger receivedID = new AtomicInteger(-1);

        onEDT(() -> {
            view.setFinishListener(receivedID::set);
            view.showMachines(model.getMachines());
            finishButton(0).doClick();
        });

        assertEquals(1, receivedID.get());
    }


    /**
     * Tests finishing without a listener.
     */
    public void testFinishWithoutListener()
    {
        model.requestMachine("Alex", MachineType.LARGE_WASHER,
            false);

        onEDT(() -> {
            view.setFinishListener(null);
            view.showMachines(model.getMachines());
            finishButton(0).doClick();
        });

        assertTrue(finishButton(0).isEnabled());
    }


    /**
     * Tests that disabled finish buttons do nothing.
     */
    public void testDisabledFinishButton()
    {
        AtomicInteger calls = new AtomicInteger();

        onEDT(() -> {
            view.setFinishListener(id -> calls.incrementAndGet());
            view.showMachines(model.getMachines());
            finishButton(0).doClick();
        });

        assertEquals(0, calls.get());
    }


    /**
     * Tests replacing displayed machine rows.
     */
    public void testReplaceMachineRows()
    {
        onEDT(() -> {
            view.showMachines(model.getMachines());

            assertEquals(8, machines().getComponentCount());

            view.showMachines(Collections.emptyList());
        });

        assertEquals(0, machines().getComponentCount());
    }


    /**
     * Tests displaying waiting lists for all equipment types.
     */
    public void testWaitingListAllTypes()
    {
        for (MachineType type : MachineType.values())
        {
            int capacity = type == MachineType.DRYER ? 4 : 2;

            for (int i = 0; i < capacity; i++)
            {
                model.requestMachine("Busy" + i, type, false);
            }

            model.requestMachine("First", type, false);
            model.requestMachine("Second", type, false);

            onEDT(() -> view.showWaitingList(
                type, model.getWaitingList(type)));

            assertEquals(2, list(type).getSize());
            assertEquals("1. First", list(type).get(0));
            assertEquals("2. Second", list(type).get(1));
        }
    }


    /**
     * Tests clearing a waiting list.
     */
    public void testReplaceAndClearWaitingList()
    {
        model.requestMachine("A", MachineType.LARGE_WASHER,
            false);
        model.requestMachine("B", MachineType.LARGE_WASHER,
            false);
        model.requestMachine("C", MachineType.LARGE_WASHER,
            false);

        onEDT(() -> view.showWaitingList(
            MachineType.LARGE_WASHER,
            model.getWaitingList(MachineType.LARGE_WASHER)));

        assertEquals(1,
            list(MachineType.LARGE_WASHER).getSize());

        onEDT(() -> view.showWaitingList(
            MachineType.LARGE_WASHER,
            Collections.emptyList()));

        assertEquals(0,
            list(MachineType.LARGE_WASHER).getSize());
    }


    /**
     * Tests that waiting lists remain independent.
     */
    public void testWaitingListIndependence()
    {
        model.requestMachine("A", MachineType.SMALL_WASHER, false);
        model.requestMachine("B", MachineType.SMALL_WASHER, false);
        model.requestMachine("C", MachineType.SMALL_WASHER, false);

        onEDT(() -> view.showWaitingList(
            MachineType.SMALL_WASHER,
            model.getWaitingList(MachineType.SMALL_WASHER)));

        assertEquals(1,
            list(MachineType.SMALL_WASHER).getSize());

        assertEquals(0,
            list(MachineType.LARGE_WASHER).getSize());

        assertEquals(0,
            list(MachineType.DRYER).getSize());
    }


    // ---------- Helper methods ----------

    private JTextField nameField()
    {
        return field("nameField", JTextField.class);
    }


    private JLabel message()
    {
        return field("messageLabel", JLabel.class);
    }


    private JButton button(String name)
    {
        return field(name, JButton.class);
    }


    private JButton dryerButton()
    {
        return button("sendToDryerButton");
    }


    private JCheckBox automaticBox()
    {
        return field("automaticDryingBox", JCheckBox.class);
    }


    private JRadioButton radio(String name)
    {
        return field(name, JRadioButton.class);
    }


    private JPanel machines()
    {
        return field("machinePanel", JPanel.class);
    }


    private JPanel machineRow(int index)
    {
        return (JPanel)machines().getComponent(index);
    }


    private JLabel machineLabel(int index)
    {
        return (JLabel)machineRow(index).getComponent(0);
    }


    private JButton finishButton(int index)
    {
        return (JButton)machineRow(index).getComponent(1);
    }


    @SuppressWarnings("unchecked")
    private DefaultListModel<String> list(MachineType type)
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
