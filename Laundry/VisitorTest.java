package Laundry;

import student.TestCase;

/**
 * Tests visitor information and drying preferences.
 *
 * @author Wenxin Zhang
 * @version 2026.11.30
 */
public class VisitorTest extends TestCase
{
    private Visitor visitor;

    /**
     * Creates a visitor before each test.
     */
    @Override
    public void setUp()
    {
        visitor = new Visitor(
            1, "John", MachineType.LARGE_WASHER);
    }

    /**
     * Tests the visitor ID.
     */
    public void testGetVisitorID()
    {
        assertEquals(1, visitor.getVisitorID());
    }

    /**
     * Tests the visitor name.
     */
    public void testGetName()
    {
        assertEquals("John", visitor.getName());
    }

    /**
     * Tests the selected equipment type.
     */
    public void testGetSelectedType()
    {
        assertEquals(
            MachineType.LARGE_WASHER,
            visitor.getSelectedType());
    }

    /**
     * The original constructor defaults to no automatic drying.
     */
    public void testDefaultDryingPreference()
    {
        assertFalse(visitor.needsDrying());
    }

    /**
     * Tests registration with automatic drying.
     */
    public void testAutomaticDrying()
    {
        Visitor washAndDry = new Visitor(
            2, "Amy", MachineType.SMALL_WASHER, true);

        assertEquals(2, washAndDry.getVisitorID());
        assertEquals("Amy", washAndDry.getName());
        assertEquals(
            MachineType.SMALL_WASHER,
            washAndDry.getSelectedType());
        assertTrue(washAndDry.needsDrying());
    }

    /**
     * Tests explicitly choosing no automatic drying.
     */
    public void testNoAutomaticDrying()
    {
        Visitor washOnly = new Visitor(
            3, "Ben", MachineType.LARGE_WASHER, false);

        assertFalse(washOnly.needsDrying());
    }
}