package com.example.formai.solutions;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.List;

import com.example.formai.support.Expense;
import com.example.formai.support.LLMProviders;
import com.example.formai.support.Project;
import com.example.formai.support.ProjectService;
import com.example.formai.views.ChatPanel;
import com.vaadin.flow.component.HasValue;
import com.vaadin.flow.component.ai.form.FormAIController;
import com.vaadin.flow.component.ai.form.ValueOptions;
import com.vaadin.flow.component.ai.orchestrator.AIOrchestrator;
import com.vaadin.flow.component.checkbox.Checkbox;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.combobox.MultiSelectComboBox;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.messages.MessageInput;
import com.vaadin.flow.component.messages.MessageList;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.textfield.NumberField;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.component.upload.UploadManager;
import com.vaadin.flow.data.binder.Binder;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;

/**
 * Reference SOLUTION for <b>Task 7 (bonus) — React to the assistant's
 * turns</b> (builds on Tasks 1–5).
 *
 * <p>
 * The orchestrator lets you observe each turn without touching the controller:
 * {@code withRequestListener} fires when a prompt is submitted (the event
 * carries the user's message), and {@code withResponseListener} fires when the
 * turn finishes — its event exposes {@code getError()} as an
 * {@link java.util.Optional}, which is empty on success and present on failure.
 * Here both are used to show a {@link Notification}.
 */
@Route("solution/7")
@PageTitle("Solution 7 - React to the assistant's turns")
public class ExpenseFormSolution7 extends HorizontalLayout {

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

    public ExpenseFormSolution7() {
        setSizeFull();

        var form = buildForm();

        var messageList = new MessageList();
        messageList.setMarkdown(true);
        var messageInput = new MessageInput();
        var uploadManager = new UploadManager(this);
        var chat = new ChatPanel(messageList, messageInput, uploadManager);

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

        // === Task 5: highlight what the AI changed ===
        var highlighted = new HashSet<HasValue<?, ?>>();
        controller.addFieldValueChangedListener(changes -> {
            highlighted.forEach(controller::hideHighlight);
            highlighted.clear();
            for (var change : changes) {
                controller.showHighlight(change.field());
                highlighted.add(change.field());
            }
        });
        for (var field : List.<HasValue<?, ?>>of(vendor, amount, currency, date,
                category, project, tags, reimbursable, notes)) {
            field.addValueChangeListener(event -> {
                if (event.isFromClient()) {
                    controller.hideHighlight(field);
                    highlighted.remove(field);
                }
            });
        }

        // === Task 7: react to the assistant's turns ===
        // The request listener fires on every submitted prompt; the response
        // listener fires when the turn ends, with the error present only on
        // failure. The response completes on a background (streaming) thread, so
        // any UI update from these listeners must go through ui.access(...).
        AIOrchestrator
                .builder(LLMProviders.openAi(), LLMProviders.systemPrompt())
                .withMessageList(messageList)
                .withInput(messageInput)
                .withFileReceiver(uploadManager)
                .withController(controller)
                .withRequestListener(event -> getUI().ifPresent(ui -> ui.access(
                        () -> Notification
                                .show("Working on: " + event.getUserMessage()))))
                .withResponseListener(event -> getUI().ifPresent(ui -> ui.access(
                        () -> Notification.show(event.getError()
                                .map(error -> "The assistant ran into a problem: "
                                        + error.getMessage())
                                .orElse("Form updated.")))))
                .build();

        add(form, chat);
        setFlexGrow(1, form);
        setFlexGrow(1, chat);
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
