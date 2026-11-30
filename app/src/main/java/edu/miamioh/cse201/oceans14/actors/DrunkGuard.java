package edu.miamioh.cse201.oceans14.actors;

import edu.miamioh.cse201.oceans14.engine.*;

import java.util.ArrayList;
import java.util.List;

public class DrunkGuard extends Actor {

    public DrunkGuard() {
        super("drunk_guard", "Drunk Guard");
    }

    /**
     * Returns the description of the actor displayed to the player.
     *
     * @return String representing the actor description text.
     */
    @Override
    public String getDescription() {
        return "A casino security guard... yeah he's been divorced before... he's also hammered";
    }

    @Override
    public List<ActionOption> getAvailableActions() {
        List<ActionOption> actions = new ArrayList<>();

        //Area for always present interactions
        actions.add(new ActionOption("ask_for_pass", "Ask him for the password"));

        // Area for conditional Interactions
        if (!GameState.hasItem("high_rollers_card")) {
            actions.add(new ActionOption("buy_high_roller", "Buy high rollers card for 100 chips"));
        }

        // End conversation
        actions.add(new ActionOption("end_conversation", "End the conversation"));

        return List.copyOf(actions);
    }

    /**
     * Performs the action ID requested
     * @param actionID The string ID of the interaction to run
     * @return InteractionResult representing the outcome of the action.
     *         In the case of an invalid action returns "No Such Action Exists" in the form
     *         of an interaction result.
     */
    @Override
    public InteractionResult performAction(String actionID) {
        // Check that the action requested exists. If not
        // Return a No Such Action Exists InteractionResult.
        if(!this.hasValidAction(actionID)) {
            return new InteractionResult(
                    new Dialogue.Error("No Such Action Exists"),
                    InteractionTransition.NONE,
                    null
            );
        }

        return switch (actionID) {
            case "ask_for_pass" -> askForPass();
            case "buy_high_roller" -> buyHighRoller();

            // End the conversation always exists
            case "end_conversation" -> endConversation();
            // Detect action IDs that are available but lack an implementation.
            default -> throw new IllegalStateException(
                    "A valid action does not exist in the performAction for " + this.getID() +
                            "\n Please make sure the list of available actions all have an action function."
            );
        };
    }

    /**
     * Talks to the guard to get password
     * @return The appropriate dialogue based on the status of the drink
     */
    private InteractionResult askForPass() {
        if (GameState.flagIsActive("has_found_drink")) {
            if (GameState.hasItem("drink")) {
                GameState.removeItem("drink");
                return new InteractionResult(
                        new Dialogue.System("HEYYYYYY- yeah yeah thanks for the drink the password is \033[1m" + CheckpointGuard.PASSWORD + "\033[0m!"),
                        InteractionTransition.NONE,
                        null
                );
            } else {
                return new InteractionResult(
                        new Dialogue.System("you already forgot? the password is \033[1m" + CheckpointGuard.PASSWORD + "\033[0m!"),
                        InteractionTransition.NONE,
                        null
                );
            }

        } else {
            return new InteractionResult(
                    new Dialogue.System("Go to hell pal"),
                    InteractionTransition.NONE,
                    null
            );
        }
    }

    /**
     * Talks to the guard to get password
     * @return The appropriate dialogue based on the status of the drink
     */
    private InteractionResult buyHighRoller() {
        if (GameState.removeChips(100)) {
            GameState.addItem("high_rollers_card");
            return new InteractionResult(
                    new Dialogue.System("Here you go pal... now I can pay alimony..."),
                    InteractionTransition.NONE,
                    null
            );
        } else {
            return new InteractionResult(
                    new Dialogue.System("Cheapskate... I'm not handing this over for only " + GameState.getChipCount() + " chips!"),
                    InteractionTransition.NONE,
                    null
            );
        }
    }

    /**
     * Ends the conversation
     *
     * @return a POP result returning to the previous interaction
     */
    private InteractionResult endConversation() {
        return new InteractionResult(
                new Dialogue.System("Seeeeee ya"),
                InteractionTransition.POP,
                null
        );
    }
}
