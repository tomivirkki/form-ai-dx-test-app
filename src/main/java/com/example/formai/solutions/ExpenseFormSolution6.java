package com.example.formai.solutions;

import java.time.LocalDate;
import java.util.List;

import com.example.formai.support.Expense;
import com.example.formai.support.LLMProviders;
import com.example.formai.support.Project;
import com.example.formai.support.ProjectService;
import com.vaadin.flow.component.ai.common.AIAttachment;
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
 * Reference SOLUTION for <b>Task 6 — Filling the form from a dropped file,
 * without a chat</b> (builds on Tasks 1–4).
 *
 * <p>
 * There is no chat panel here: the form fills the whole view and is wrapped in
 * an {@link UploadDropZone}. When a receipt is dropped, the in-memory upload
 * handler hands us the bytes, and we drive the assistant from code with the new
 * {@code prompt(message, attachments)} overload — passing the dropped file as an
 * {@link AIAttachment}, with no typed chat message involved.
 *
 * <p>
 * Starting point: {@link com.example.formai.views.ReceiptDropView}, which
 * already contains all of this except the {@code AIAttachment} and the
 * {@code prompt(message, attachments)} call in the upload handler.
 */
@Route("solution/6")
@PageTitle("Solution 6 - Filling the form from a dropped file")
public class ExpenseFormSolution6 extends HorizontalLayout {

    private final ProjectService projectService = new ProjectService();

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

    private AIOrchestrator orchestrator;

    public ExpenseFormSolution6() {
        setSizeFull();

        var form = buildForm();

        // === Task 1 + Task 4: connect the form to the AI through the binder ===
        var controller = new FormAIController(form, binder);

        // === Task 2: guide and protect fields ===
        controller.ignore(internalRef);
        controller.describe(notes,
                "A one-sentence business justification for the expense. "
                        + "Do not repeat the vendor or amount here.");

        // === Task 3: constrain values to known options ===
        controller.valueOptions(ValueOptions.forField(project)
                .options((filter, limit) -> projectService.search(filter,
                        limit).stream().map(Project::name).toList()),
                projectService::findByName);

        // === Task 6: no chat — drive the assistant from a dropped file ===
        // No message list or input is wired; we call prompt(...) ourselves.
        orchestrator = AIOrchestrator
                .builder(LLMProviders.openAi(), LLMProviders.systemPrompt())
                .withController(controller).build();

        // Receive the dropped receipt in memory, then hand it to the assistant
        // via the prompt(message, attachments) overload. The handler runs on an
        // upload request thread, so update the UI inside ui.access(...).
        var uploadHandler = UploadHandler.inMemory((metadata, data) -> {
            var attachment = new AIAttachment(metadata.fileName(),
                    metadata.contentType(), data);
            getUI().ifPresent(ui -> ui.access(() -> orchestrator.prompt(
                    "Fill the expense form from this receipt.",
                    List.of(attachment))));
        });
        var uploadManager = new UploadManager(this, uploadHandler);

        // Drop the receipt anywhere on the form to fill it.
        var dropZone = new UploadDropZone(form, uploadManager);
        dropZone.setSizeFull();

        add(dropZone);
        setFlexGrow(1, dropZone);
    }

    private FormLayout buildForm() {
        currency.setItems("EUR", "USD", "GBP", "SEK", "JPY");
        category.setItems("Travel", "Meals", "Lodging", "Office supplies",
                "Software", "Other");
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
