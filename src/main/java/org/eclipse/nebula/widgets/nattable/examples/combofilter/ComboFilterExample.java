package org.eclipse.nebula.widgets.nattable.examples.combofilter;

import ca.odell.glazedlists.EventList;
import ca.odell.glazedlists.FilterList;
import ca.odell.glazedlists.GlazedLists;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;
import org.eclipse.nebula.widgets.nattable.NatTable;
import org.eclipse.nebula.widgets.nattable.config.AbstractRegistryConfiguration;
import org.eclipse.nebula.widgets.nattable.config.ConfigRegistry;
import org.eclipse.nebula.widgets.nattable.config.DefaultNatTableStyleConfiguration;
import org.eclipse.nebula.widgets.nattable.config.IConfigRegistry;
import org.eclipse.nebula.widgets.nattable.data.ExtendedReflectiveColumnPropertyAccessor;
import org.eclipse.nebula.widgets.nattable.data.IColumnPropertyAccessor;
import org.eclipse.nebula.widgets.nattable.data.IDataProvider;
import org.eclipse.nebula.widgets.nattable.data.ListDataProvider;
import org.eclipse.nebula.widgets.nattable.data.convert.ContextualDisplayConverter;
import org.eclipse.nebula.widgets.nattable.data.convert.DefaultDisplayConverter;
import org.eclipse.nebula.widgets.nattable.dataset.person.Person;
import org.eclipse.nebula.widgets.nattable.dataset.person.Person.Gender;
import org.eclipse.nebula.widgets.nattable.dataset.person.PersonService;
import org.eclipse.nebula.widgets.nattable.edit.EditConfigAttributes;
import org.eclipse.nebula.widgets.nattable.edit.editor.ComboBoxCellEditor;
import org.eclipse.nebula.widgets.nattable.edit.editor.TextCellEditor;
import org.eclipse.nebula.widgets.nattable.extension.glazedlists.filterrow.ComboBoxFilterRowHeaderComposite;
import org.eclipse.nebula.widgets.nattable.extension.glazedlists.filterrow.ComboBoxGlazedListsFilterStrategy;
import org.eclipse.nebula.widgets.nattable.extension.glazedlists.filterrow.GlazedListsFilterRowComboBoxDataProvider;
import org.eclipse.nebula.widgets.nattable.filterrow.FilterRowDataLayer;
import org.eclipse.nebula.widgets.nattable.filterrow.combobox.ComboBoxFilterIconPainter;
import org.eclipse.nebula.widgets.nattable.filterrow.combobox.ComboBoxFilterRowConfiguration;
import org.eclipse.nebula.widgets.nattable.filterrow.combobox.FilterRowComboBoxCellEditor;
import org.eclipse.nebula.widgets.nattable.filterrow.config.FilterRowConfigAttributes;
import org.eclipse.nebula.widgets.nattable.grid.data.DefaultColumnHeaderDataProvider;
import org.eclipse.nebula.widgets.nattable.grid.data.DefaultCornerDataProvider;
import org.eclipse.nebula.widgets.nattable.grid.data.DefaultRowHeaderDataProvider;
import org.eclipse.nebula.widgets.nattable.grid.layer.ColumnHeaderLayer;
import org.eclipse.nebula.widgets.nattable.grid.layer.CornerLayer;
import org.eclipse.nebula.widgets.nattable.grid.layer.DefaultColumnHeaderDataLayer;
import org.eclipse.nebula.widgets.nattable.grid.layer.DefaultRowHeaderDataLayer;
import org.eclipse.nebula.widgets.nattable.grid.layer.GridLayer;
import org.eclipse.nebula.widgets.nattable.grid.layer.RowHeaderLayer;
import org.eclipse.nebula.widgets.nattable.layer.AbstractIndexLayerTransform;
import org.eclipse.nebula.widgets.nattable.layer.AbstractLayerTransform;
import org.eclipse.nebula.widgets.nattable.layer.DataLayer;
import org.eclipse.nebula.widgets.nattable.layer.ILayer;
import org.eclipse.nebula.widgets.nattable.layer.cell.ColumnLabelAccumulator;
import org.eclipse.nebula.widgets.nattable.layer.cell.ILayerCell;
import org.eclipse.nebula.widgets.nattable.selection.SelectionLayer;
import org.eclipse.nebula.widgets.nattable.style.DisplayMode;
import org.eclipse.nebula.widgets.nattable.style.theme.ModernNatTableThemeConfiguration;
import org.eclipse.swt.SWT;
import org.eclipse.swt.layout.GridData;
import org.eclipse.swt.layout.GridLayout;
import org.eclipse.swt.widgets.Display;
import org.eclipse.swt.widgets.Shell;

public class ComboFilterExample {

    private static final int FIRSTNAME_COLUMN_POSITION = 0;
    private static final int GENDER_COLUMN_POSITION = 1;

    private final String[] propertyNames = {"firstName", "gender"};

    private final Map<String, String> propertyToLabelMap = Map.of(
            "firstName", "Firstname",
            "gender", "Gender");

    private final List<Person> mixedPersons = PersonService.getPersons(20);

    // on mac, needs jvm option: -XstartOnFirstThread
    // on linux, needs env: GDK_BACKEND=x11
    public static void main(String[] args) {
        Shell shell = new Shell(Display.getDefault(), SWT.SHELL_TRIM);
        shell.setLayout(new GridLayout(1, false));
        ComboFilterExample example = new ComboFilterExample();
        example.createExampleControl(shell);
        shell.setMaximized(true);
        shell.open();
        while (!shell.isDisposed()) {
            if (!Display.getDefault().readAndDispatch()) {
                Display.getDefault().sleep();
            }
        }
        Display.getDefault().dispose();
    }

    public void createExampleControl(Shell shell) {

        // create a new ConfigRegistry which will be needed for GlazedLists
        // handling
        ConfigRegistry configRegistry = new ConfigRegistry();

        IColumnPropertyAccessor<Person> columnPropertyAccessor =
                new ExtendedReflectiveColumnPropertyAccessor<>(propertyNames);

        BodyLayerStack<Person> bodyLayerStack =
                new BodyLayerStack<>(
                        this.mixedPersons,
                        columnPropertyAccessor);

        // build the column header layer
        ColumnHeaderLayerStack<Person> columnHeaderLayerStack =
                new ColumnHeaderLayerStack<>(
                        propertyNames,
                        propertyToLabelMap,
                        columnPropertyAccessor,
                        bodyLayerStack,
                        configRegistry);

        IDataProvider rowHeaderDataProvider =
                new DefaultRowHeaderDataProvider(bodyLayerStack.getBodyDataProvider());
        DataLayer rowHeaderDataLayer =
                new DefaultRowHeaderDataLayer(rowHeaderDataProvider);

        RowHeaderLayer rowHeaderLayer =
                new RowHeaderLayer(
                        rowHeaderDataLayer,
                        bodyLayerStack,
                        bodyLayerStack.getSelectionLayer());

        // build the corner layer
        IDataProvider cornerDataProvider =
                new DefaultCornerDataProvider(
                        columnHeaderLayerStack.getColumnHeaderDataProvider(),
                        rowHeaderDataProvider);
        DataLayer cornerDataLayer =
                new DataLayer(cornerDataProvider);
        ILayer cornerLayer =
                new CornerLayer(
                        cornerDataLayer,
                        rowHeaderLayer,
                        columnHeaderLayerStack);

        // build the grid layer
        GridLayer gridLayer =
                new GridLayer(
                        bodyLayerStack,
                        columnHeaderLayerStack,
                        rowHeaderLayer,
                        cornerLayer);

        // turn the auto configuration off as we want to add our header menu
        // configuration
        NatTable natTable = new NatTable(shell, gridLayer, false);
        natTable.setLayoutData(new GridData(SWT.FILL, SWT.FILL, true, true));

        // as the autoconfiguration of the NatTable is turned off, we have to
        // add the DefaultNatTableStyleConfiguration and the ConfigRegistry
        // manually
        natTable.setConfigRegistry(configRegistry);
        natTable.addConfiguration(new DefaultNatTableStyleConfiguration());

        natTable.configure();

        natTable.setTheme(new ModernNatTableThemeConfiguration());
    }

    /**
     * Always encapsulate the body layer stack in an AbstractLayerTransform to
     * ensure that the index transformations are performed in later commands.
     *
     * @param <T>
     */
    static class BodyLayerStack<T> extends AbstractIndexLayerTransform {

        private final FilterList<T> filterList;

        private final ListDataProvider<T> bodyDataProvider;

        private final SelectionLayer selectionLayer;

        public BodyLayerStack(List<T> values, IColumnPropertyAccessor<T> columnPropertyAccessor) {
            // wrapping of the list to show into GlazedLists
            // see http://publicobject.com/glazedlists/ for further information
            EventList<T> eventList = GlazedLists.eventList(values);
            this.filterList = new FilterList<>(eventList);
            this.bodyDataProvider =
                    new ListDataProvider<>(this.filterList, columnPropertyAccessor);
            DataLayer bodyDataLayer = new DataLayer(getBodyDataProvider());
            bodyDataLayer.setConfigLabelAccumulator(new ColumnLabelAccumulator());
            this.selectionLayer = new SelectionLayer(bodyDataLayer);
            setUnderlyingLayer(selectionLayer);
        }

        public SelectionLayer getSelectionLayer() {
            return this.selectionLayer;
        }

        public FilterList<T> getFilterList() {
            return this.filterList;
        }

        public ListDataProvider<T> getBodyDataProvider() {
            return this.bodyDataProvider;
        }
    }

    /**
     * The column header layer stack wrapped in a class for better
     * encapsulation.
     *
     * @param <T>
     */
    static class ColumnHeaderLayerStack<T> extends AbstractLayerTransform {
        private final IDataProvider columnHeaderDataProvider;

        public ColumnHeaderLayerStack(
                String[] propertyNames,
                Map<String, String> propertyToLabelMap,
                IColumnPropertyAccessor<T> columnPropertyAccessor,
                BodyLayerStack<T> bodyLayerStack,
                IConfigRegistry configRegistry) {

            // build the column header layer
            this.columnHeaderDataProvider =
                    new DefaultColumnHeaderDataProvider(propertyNames, propertyToLabelMap);
            DataLayer columnHeaderDataLayer = new DefaultColumnHeaderDataLayer(this.columnHeaderDataProvider);

            ColumnHeaderLayer columnHeaderLayer = new ColumnHeaderLayer(
                    columnHeaderDataLayer,
                    bodyLayerStack,
                    bodyLayerStack.getSelectionLayer(),
                    false);


            // Create a customized FilterRowComboBoxDataProvider that
            // distincts the empty string and null from the collected values.
            // This way null and "" entries in the collection are treated the
            // same way and there is only a single "empty" entry in the
            // dropdown.
            GlazedListsFilterRowComboBoxDataProvider<T> filterRowComboBoxDataProvider = new GlazedListsFilterRowComboBoxDataProvider<>(
                    bodyLayerStack.getSelectionLayer(),
                    bodyLayerStack.getFilterList(),
                    columnPropertyAccessor);
            filterRowComboBoxDataProvider.setCachingEnabled(true);
            // this.filterRowComboBoxDataProvider.disableUpdateEvents();

            ComboBoxGlazedListsFilterStrategy<T> filterStrategy = new ComboBoxGlazedListsFilterStrategy<>(
                    filterRowComboBoxDataProvider,
                    bodyLayerStack.getFilterList(),
                    columnPropertyAccessor,
                    configRegistry);

            // create the ComboBoxFilterRowHeaderComposite without the default
            // configuration
            ComboBoxFilterRowHeaderComposite<T> filterRowHeaderLayer = new ComboBoxFilterRowHeaderComposite<>(
                    filterStrategy,
                    filterRowComboBoxDataProvider,
                    columnHeaderLayer,
                    this.columnHeaderDataProvider,
                    configRegistry,
                    false);

            filterRowComboBoxDataProvider.setFilterCollection(bodyLayerStack.getFilterList(), filterRowHeaderLayer);

            // add a default ComboBoxFilterRowConfiguration with an updated
            // editor that shows a filter icon if a filter is applied
            FilterRowComboBoxCellEditor filterEditor = new FilterRowComboBoxCellEditor(filterRowComboBoxDataProvider, 10);
            filterEditor.configureDropdownFilter(true, true, true);
            filterEditor.setLinkItemAndCheckbox(true);
            filterRowHeaderLayer.addConfiguration(
                    new ComboBoxFilterRowConfiguration(
                            filterEditor,
                            new ComboBoxFilterIconPainter(filterRowComboBoxDataProvider),
                            filterRowComboBoxDataProvider));

            // add the specialized configuration to the
            // ComboBoxFilterRowHeaderComposite
            filterRowHeaderLayer.addConfiguration(new FilterRowConfiguration());

            setUnderlyingLayer(filterRowHeaderLayer);
        }

        public IDataProvider getColumnHeaderDataProvider() {
            return this.columnHeaderDataProvider;
        }
    }

    static class FilterRowConfiguration extends AbstractRegistryConfiguration {

        @Override
        public void configureRegistry(IConfigRegistry configRegistry) {
            // Firstname
            configRegistry.registerConfigAttribute(
                    EditConfigAttributes.CELL_EDITOR,
                    new TextCellEditor(),
                    DisplayMode.NORMAL,
                    FilterRowDataLayer.FILTER_ROW_COLUMN_LABEL_PREFIX
                            + FIRSTNAME_COLUMN_POSITION);
            configRegistry.registerConfigAttribute(
                    FilterRowConfigAttributes.FILTER_CONTENT_DISPLAY_CONVERTER,
                    new DefaultDisplayConverter(),
                    DisplayMode.NORMAL,
                    FilterRowDataLayer.FILTER_ROW_COLUMN_LABEL_PREFIX
                            + FIRSTNAME_COLUMN_POSITION);
            // Gender
            configRegistry.registerConfigAttribute(
                    EditConfigAttributes.CELL_EDITOR,
                    new ComboBoxCellEditor(Arrays.asList(
                            Gender.FEMALE.toString(),
                            Gender.MALE.toString())),
                    DisplayMode.NORMAL,
                    FilterRowDataLayer.FILTER_ROW_COLUMN_LABEL_PREFIX
                            + GENDER_COLUMN_POSITION);
            configRegistry.registerConfigAttribute(
                    FilterRowConfigAttributes.FILTER_DISPLAY_CONVERTER,
                    new CustomFilterRowRegularExpressionConverter(),
                    DisplayMode.NORMAL,
                    FilterRowDataLayer.FILTER_ROW_COLUMN_LABEL_PREFIX
                            + GENDER_COLUMN_POSITION);
            configRegistry.registerConfigAttribute(
                    FilterRowConfigAttributes.FILTER_CONTENT_DISPLAY_CONVERTER,
                    new DefaultDisplayConverter(),
                    DisplayMode.NORMAL,
                    FilterRowDataLayer.FILTER_ROW_COLUMN_LABEL_PREFIX
                            + GENDER_COLUMN_POSITION);
        }
    }

    static class CustomFilterRowRegularExpressionConverter extends ContextualDisplayConverter {

        @Override
        public Object canonicalToDisplayValue(ILayerCell cell, IConfigRegistry configRegistry, Object canonicalValue) {
            if (canonicalValue == null) {
                return null;
            }
            return "^" + Pattern.quote(canonicalValue.toString()) + "$";
        }

        @Override
        public Object displayToCanonicalValue(ILayerCell cell, IConfigRegistry configRegistry, Object displayValue) {
            return null;
        }
    }
}
