package com.example.formai.views;

import java.time.LocalDate;

import com.example.formai.support.Expense;
import com.example.formai.support.LLMProviders;
import com.example.formai.support.Project;
import com.example.formai.support.ProjectService;
import com.vaadin.flow.component.ai.orchestrator.AIOrchestrator;
import com.vaadin.flow.component.checkbox.Checkbox;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.combobox.MultiSelectComboBox;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.messages.MessageInput;
import com.vaadin.flow.component.messages.MessageList;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.textfield.NumberField;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.component.upload.UploadManager;
import com.vaadin.flow.data.binder.Binder;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;

/**
 * DEVELOPMENT VIEW for the FormAIController DX test.
 *
 * <p>
 * The expense form, its {@link Binder} with validation, and a chat panel
 * (message list, message input, and a button for attaching files) are already
 * here. Nothing is connected to the AI yet — that is what the tasks below are
 * about. Work through them in order, editing this file as you go.
 *
 * <h2>Task 1. Fill a form with the AI</h2>
 * <p>
 * Your goal is to let the user fill the expense form by chatting with the
 * assistant in the panel on the right, instead of typing into the fields by
 * hand. The form and the chat components already exist in the view. You need to
 * find the appropriate Vaadin API to connect the form to the AI so the
 * assistant can read and populate the fields.
 * <ol>
 * <li>Connect the existing expense form to the AI assistant so that a typed
 * prompt fills the matching fields.</li>
 * <li>Verify it by sending a prompt such as: <em>"Lunch with the design team at
 * Café Rivoli yesterday, 42.50 euros, paid by card."</em></li>
 * <li>Try a prompt that only mentions some of the fields and confirm the others
 * are left untouched.</li>
 * <li>Attach a receipt image (restaurant-receipt.png) to the chat message and ask
 * the assistant to fill the form from it.</li>
 * </ol>
 * <p>
 * <b>Note:</b> the <b>Project</b> field won't be filled by the assistant yet —
 * it is loaded from a service and is intentionally not exposed to the AI here.
 * Making the assistant pick a project is <b>Task 3</b>, so if a project you
 * mention is left empty for now, that is expected and not a mistake. The other
 * fields should fill.
 * <p>
 * For this first task, only connect the form. Guiding and protecting fields
 * (Task 2), constraining options (Task 3), and applying validation through the
 * {@code Binder} (Task 4) come later — you don't need to configure any of that
 * yet.
 *
 * <h2>Task 2. Guiding and protecting fields</h2>
 * <p>
 * The form has an <b>Internal reference</b> field that the AI must never read or
 * write, and a <b>Notes</b> field whose intended content is not obvious from its
 * label alone.
 * <ol>
 * <li>Make sure the AI cannot see or change the <b>Internal reference</b>
 * field.</li>
 * <li>Give the AI extra guidance for the <b>Notes</b> field so it knows to put a
 * short business justification there (and not, say, a copy of the vendor
 * name).</li>
 * <li>Verify both: confirm the internal reference stays untouched and that a
 * prompt produces a sensible note.</li>
 * </ol>
 *
 * <h2>Task 3. Constraining values to known options</h2>
 * <p>
 * The <b>Project</b> field is backed by a large list loaded from a service, and
 * the AI must only ever pick a real project from it — never invent its own. (The
 * <b>Currency</b> and <b>Category</b> fields use fixed, in-memory option lists,
 * so the AI is already constrained to those automatically.)
 * <ol>
 * <li>Make the AI able to search the project list and pick a valid project,
 * instead of receiving the full list up front.</li>
 * <li>Verify with a prompt that names a project only loosely (e.g. <em>"bill
 * this to the Helsinki harbour redesign"</em>) and confirm a real project is
 * selected.</li>
 * </ol>
 *
 * <h2>Task 4. Validating the AI's input</h2>
 * <p>
 * The form is backed by a bean with validation rules: vendor is required, amount
 * must be positive, amounts over 500 require a note explaining the expense, and
 * the date cannot be in the future.
 * <ol>
 * <li>Connect the AI to the form's existing {@code Binder} so the same
 * validators apply to values the AI writes.</li>
 * <li>Send a prompt that violates a rule — for example an amount of <em>"minus
 * 20 euros"</em>, a date <em>"next month"</em>, or a large expense with no
 * justification such as <em>"Team offsite dinner, 850 euros"</em> — and observe
 * what happens.</li>
 * <li>Confirm that an invalid value does not silently land in the form and that
 * the assistant is able to correct itself within the same message (for the large
 * expense, it should add a note rather than drop the amount).</li>
 * </ol>
 *
 * <h2>Task 5. Highlighting what the AI changed</h2>
 * <p>
 * When the assistant fills several fields at once it is hard for the user to see
 * what actually changed.
 * <ol>
 * <li>After each AI response, briefly highlight the fields whose value the AI
 * changed.</li>
 * <li>Clear the highlight when the user starts editing a field (or after a short
 * delay).</li>
 * <li>Verify by sending a prompt that changes only a couple of fields and
 * confirm only those are highlighted.</li>
 * </ol>
 *
 * <h2>Task 6. Filling the form from a dropped file, without a chat</h2>
 * <p>
 * So far the assistant has been driven through the chat panel. But not every
 * application wants a chat — sometimes the user should just drop a receipt onto
 * the form and have it filled, with no conversation at all. The assistant can
 * also be driven from your own code, including with an attached file.
 * <ol>
 * <li>Remove the chat panel (message list and message input) from the view so
 * only the form remains.</li>
 * <li>Let the user drop a receipt image or PDF directly onto the form.</li>
 * <li>When a file is dropped, fill the form by prompting the orchestrator
 * programmatically — sending it the dropped file directly, instead of going
 * through the chat UI.</li>
 * <li>Verify by dropping a receipt and confirming the form fields are
 * populated.</li>
 * </ol>
 *
 * <h2>Task 7 (bonus). React to the assistant's turns</h2>
 * <p>
 * Give the user some feedback around each AI turn — for example a brief
 * notification when the assistant starts working on a prompt, and another when
 * it finishes (or if something goes wrong). This is done at the orchestrator
 * level, without changing the controller: look for hooks that let you observe a
 * turn beginning and ending.
 * <ol>
 * <li>Show some feedback when a prompt is submitted to the assistant.</li>
 * <li>Show feedback when the turn finishes, distinguishing success from
 * failure.</li>
 * <li>Verify by sending a prompt (and one that fails, e.g. an impossible
 * request) and watching the feedback for each case.</li>
 * </ol>
 */
@Route("")
@PageTitle("Expense report")
public class ExpenseFormView extends HorizontalLayout {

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

    public ExpenseFormView() {
        setSizeFull();

        var form = buildForm();

        var messageList = new MessageList();
        messageList.setMarkdown(true);
        var messageInput = new MessageInput();
        var uploadManager = new UploadManager(this);
        var chat = new ChatPanel(messageList, messageInput, uploadManager);


        // Set up the AI orchestrator
        AIOrchestrator
                .builder(LLMProviders.openAi(), LLMProviders.systemPrompt())
                .withMessageList(messageList)
                .withInput(messageInput)
                .withFileReceiver(uploadManager)
                .build();

        add(form, chat);
        setFlexGrow(1, form);
        setFlexGrow(1, chat);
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
