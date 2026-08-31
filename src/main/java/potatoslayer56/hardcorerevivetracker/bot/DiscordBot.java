import discord4j.core.DiscordClient;
import java.nio.file.Files;
import java.nio.file.Path;

public class DiscordBot {
    public static void start() {
        String TOKEN = Files.readString(Path.of(".env"))
        DiscordClient client = DiscordClient.create(TOKEN);
        // Get our application's ID
        long applicationId = client.getRestClient().getApplicationId().block();

        // Build our command's definition
        ApplicationCommandRequest addReviveCmdRequest = ApplicationCommandRequest.builder()
                .name("addrevive")
                .description("Adds a revive to the specified player")
                .addOption(ApplicationCommandOptionData.builder()
                        .name("ign")
                        .description("Your Username")
                        .type(ApplicationCommandOption.Type.STRING.getValue())
                        .required(true)
                        .build()
                ).build();

        // Create the command with Discord
        client.getRestClient().getApplicationService()
                .createGlobalApplicationCommand(applicationId, addReviveCmdRequest)
                .subscribe();

        client.on(ChatInputInteractionEvent.class, event -> {
            if (event.getCommandName().equals("addrevive")) {
        /*
        Since slash command options are optional according to discord, we will wrap it into the following function
        that gets the value of our option as a String without chaining several .get() on all the optional values
        In this case, there is no fear it will return empty/null as this is marked "required: true" in our json.
         */
                String name = event.getOption("ign")
                        .flatMap(ApplicationCommandInteractionOption::getValue)
                        .map(ApplicationCommandInteractionOptionValue::asString)
                        .get(); //This is warning us that we didn't check if its present, we can ignore this on required options

                //Reply to the slash command, with the name the user supplied
                return event.reply()
                        .withEphemeral(true)
                        .withContent("Revive added to " + name);
            }
        }).subscribe();
    }
}