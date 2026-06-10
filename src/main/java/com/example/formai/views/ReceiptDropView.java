package com.example.formai.views;

import java.time.LocalDate;

import com.example.formai.support.Expense;
import com.example.formai.support.LLMProviders;
import com.example.formai.support.Project;
import com.example.formai.support.ProjectService;
import com.vaadin.flow.component.ai.form.FormAIController;
import com.vaadin.flow.component.ai.form.ValueOptions;
import com.vaadin.flow.component.ai.orchestrator.AIOrchestrator;
import com.vaadin.flow.component.checkbox.Checkbox;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.combobox.MultiSelectComboBox;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.textfield.NumberField;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.component.upload.UploadDropZone;
import com.vaadin.flow.component.upload.UploadManager;
import com.vaadin.flow.data.binder.Binder;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.server.streams.UploadHandler;

/**
 * DEVELOPMENT VIEW for <b>Task 6</b> of the FormAIController DX test.
 *
 * <p>
 * Unlike the main {@link ExpenseFormView}, there is no chat here. The plumbing
 * that is not the point of this task is already done: the form is wrapped in
 * an {@link UploadDropZone}, an in-memory {@link UploadHandler} receives the
 * dropped file's bytes, the {@link FormAIController} is configured as in
 * Tasks 1–4, and the orchestrator is built without any chat components. Your
 * job is only the AI part — see the TODO in the constructor and
 * {@code TASKS.md} in the project root.
 */
@Route("receipt-drop")
@PageTitle("Expense report - receipt drop")
public class ReceiptDropView extends HorizontalLayout {

    private final ProjectService projectService = new ProjectService();

    // --- Form fields ---
    private final TextField vendor = new TextField("Vendor");
    private final NumberField amount = new NumberField("Amount");
    private final ComboBox<String> currency = new ComboBox<>("Currency");
    private final DatePicker date = new DatePicker("Expense date");
    private final ComboBox<String> category = new ComboBox<>("Category");
    private final ComboBox<Project> project = new ComboBox<>("Project");
    private final MultiSelectComboBox<String> tags = new MultiSelectComboBox<>(
            "Tags");
    private final Checkbox reimbursable = new Checkbox("Reimbursable");
    private final TextArea notes = new TextArea("Notes");
    private final TextField internalRef = new TextField("Internal reference");

    private final Binder<Expense> binder = new Binder<>(Expense.class);

    final AIOrchestrator orchestrator;

    public ReceiptDropView() {
        setSizeFull();

        var form = buildForm();

        // The controller is configured as in Tasks 1-4.
        var controller = new FormAIController(form, binder);
        controller.ignore(internalRef);
        controller.describe(notes,
                "A single sentence starting with 'Justification:', for "
                        + "example 'Justification: client relationship "
                        + "lunch.' Always write this note when filling other "
                        + "fields, even if the user did not ask for one.");
        controller.valueOptions(ValueOptions.forField(project)
                .options((filter, limit) -> projectService.search(filter,
                        limit).stream().map(Project::name).toList()),
                projectService::findByName);

        // No chat: the orchestrator is not connected to a message list or
        // input.
        orchestrator = AIOrchestrator
                .builder(LLMProviders.openAi(), LLMProviders.systemPrompt())
                .withController(controller)
                .build();

        // The upload handler receives the dropped file's bytes in memory.
        // Note: it runs on an upload request thread, not the UI thread, so
        // anything that touches the UI must go through ui.access(...).
        var uploadHandler = UploadHandler.inMemory((metadata, data) -> {
            // TODO Task 6: make the dropped file fill the form.
        });
        var uploadManager = new UploadManager(this, uploadHandler);

        // Dropping a file anywhere on the form triggers the upload handler.
        var dropZone = new UploadDropZone(form, uploadManager);
        dropZone.setSizeFull();

        add(dropZone);
        setFlexGrow(1, dropZone);
    }

    private FormLayout buildForm() {
        currency.setItems("EUR", "USD", "GBP", "SEK", "JPY");
        category.setItems("Travel", "Meals", "Lodging", "Office supplies",
                "Software", "Other");
        // The project list is large, so it is loaded lazily from the service
        // as the user types rather than set as a fixed list of items.
        project.setItems(query -> projectService
                .search(query.getFilter().orElse(""), query.getOffset(),
                        query.getLimit())
                .stream());
        project.setItemLabelGenerator(Project::name);
        tags.setItems("Billable", "Client", "Conference", "Recurring", "Team");

        internalRef.setHelperText("System-generated ID. Do not edit.");
        internalRef.setReadOnly(true);

        binder.forField(vendor).asRequired("Vendor is required")
                .bind(Expense::getVendor, Expense::setVendor);
        binder.forField(amount)
                .withValidator(value -> value != null && value > 0,
                        "Amount must be positive")
                .withValidator(
                        value -> value == null || value <= 500
                                || (notes.getValue() != null
                                        && !notes.getValue().isBlank()),
                        "Amounts over 500 require a note explaining the "
                                + "expense")
                .bind(Expense::getAmount, Expense::setAmount);
        binder.forField(date)
                .withValidator(value -> value == null
                        || !value.isAfter(LocalDate.now()),
                        "Date cannot be in the future")
                .bind(Expense::getDate, Expense::setDate);
        binder.bind(currency, Expense::getCurrency, Expense::setCurrency);
        binder.bind(category, Expense::getCategory, Expense::setCategory);
        binder.bind(project, Expense::getProject, Expense::setProject);
        binder.bind(tags, Expense::getTags, Expense::setTags);
        binder.bind(reimbursable, Expense::isReimbursable,
                Expense::setReimbursable);
        binder.bind(notes, Expense::getNotes, Expense::setNotes);
        binder.bind(internalRef, Expense::getInternalRef,
                Expense::setInternalRef);
        var expense = new Expense();
        expense.setInternalRef("EXP-2026-000812");
        binder.setBean(expense);

        var form = new FormLayout(vendor, amount, currency, date, category,
                project, tags, reimbursable, notes, internalRef);
        form.setMaxWidth("480px");
        return form;
    }
}
