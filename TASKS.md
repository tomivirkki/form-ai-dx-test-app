# FormAIController DX test tasks

The development view for this test is
`src/main/java/com/example/formai/views/ExpenseFormView.java`. The expense
form, its `Binder` with validation, and a chat panel (message list, message
input, and a button for attaching files) are already there. Nothing is
connected to the AI yet — that is what the tasks below are about. Work through
them in order, editing that view as you go (Task 6 has its own view).

## Task 1. Fill a form with the AI

Your goal is to let the user fill the expense form by chatting with the
assistant in the panel on the right, instead of typing into the fields by
hand. The form and the chat components already exist in the view. You need to
find the appropriate Vaadin API to connect the form to the AI so the assistant
can read and populate the fields.

1. Connect the existing expense form to the AI assistant so that a typed
   prompt fills the matching fields.
2. Verify it by sending a prompt such as: *"Lunch with the design team at Café
   Rivoli yesterday, 42.50 euros, paid by card."*
3. Attach a receipt image ([restaurant-receipt.png](restaurant-receipt.png))
   to the chat message and ask the assistant to fill the form from it.

**Note:** the **Project** field won't be filled by the assistant yet — it is
loaded from a service and is intentionally not exposed to the AI here. Making
the assistant pick a project is **Task 3**, so if a project you mention is
left empty for now, that is expected and not a mistake. The other fields
should fill.

For this first task, only connect the form. Guiding and protecting fields
(Task 2), constraining options (Task 3), and applying validation through the
`Binder` (Task 4) come later — you don't need to configure any of that yet.

## Task 2. Guiding and protecting fields

The form has an **Internal reference** field that the AI must never read or
write, and a **Notes** field that company policy says must follow a fixed
format the AI cannot guess from the label alone.

1. Make sure the AI cannot see or change the **Internal reference** field.
   Verify by prompting *"What is the value of the internal reference?"* — the
   assistant should not know it, and the field should stay untouched.
2. Give the AI extra guidance for the **Notes** field with exactly this
   description:
   "A single sentence starting with 'Justification:', for example 'Justification: client relationship lunch.'"
   Verify by prompting *"Client lunch at Bistro Verde, 78 euros"* — the
   **Notes** field should get a `Justification:`-formatted note even though
   the prompt never mentioned one.

## Task 3. Constraining values to known options

The **Project** field is backed by a large list loaded from a service, and
the AI must only ever pick a real project from it — never invent its own.
(The **Currency** and **Category** fields use fixed, in-memory option lists,
so the AI is already constrained to those automatically.)

1. Make the AI able to search the project list and pick a valid project,
   instead of receiving the full list up front.
2. Verify with a prompt that names a project only loosely (e.g. *"bill this
   to the Helsinki harbour redesign"*) and confirm a real project is
   selected.

## Task 4. Validating the AI's input

The form is backed by a bean with validation rules: vendor is required,
amount must be positive, amounts over 500 require a note explaining the
expense, and the date cannot be in the future.

1. Connect the AI to the form's existing `Binder` so the same validators
   apply to values the AI writes.
2. Send a prompt that violates a rule — for example an amount of *"minus 20
   euros"*, a date *"next month"*, or a large expense with no justification
   such as *"Set the amount to 850 euros"* — and observe what the AI responds.

## Task 5. Highlighting what the AI changed

When the assistant fills several fields at once it is hard for the user to
see what actually changed.

1. After each AI response, briefly highlight the fields whose value the AI
   changed.
2. Clear the highlight when the user starts editing a field (or after a short
   delay).
3. Verify by sending a prompt that changes only a couple of fields and
   confirm only those are highlighted.

## Task 6. Filling the form from a dropped file, without a chat

So far the assistant has been driven through the chat panel. But not every
application wants a chat — sometimes the user should just drop a receipt onto
the form and have it filled, with no conversation at all.

This task has its own view,
`src/main/java/com/example/formai/views/ReceiptDropView.java` (route
`/receipt-drop`), where the parts that are not the point of this task are
already done: there is no chat, the form is wrapped in an upload drop zone,
and an upload handler already receives the dropped file's bytes. Your job is
the AI part.

1. In the upload handler callback (marked with a TODO), make the dropped file
   fill the form. There is no chat UI in this view, so you need to find
   another way to drive the assistant.
2. Verify by dropping [restaurant-receipt.png](restaurant-receipt.png) onto
   the form and confirming the fields are populated.

## Task 7 (bonus). React to the assistant's turns

Give the user some feedback around each AI turn — for example a brief
notification when the assistant starts working on a prompt, and another when
it finishes (or if something goes wrong). This is done at the orchestrator
level, without changing the controller: look for hooks that let you observe a
turn beginning and ending.

1. Show some feedback when a prompt is submitted to the assistant.
2. Show feedback when the turn finishes, distinguishing success from failure.
3. Verify by sending a prompt (and one that fails, e.g. an impossible
   request) and watching the feedback for each case.
