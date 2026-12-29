package world.betterserver.server.service.discord.listener;

import lombok.RequiredArgsConstructor;
import net.dv8tion.jda.api.entities.Guild;
import net.dv8tion.jda.api.events.guild.GuildReadyEvent;
import net.dv8tion.jda.api.events.guild.member.GuildMemberRemoveEvent;
import net.dv8tion.jda.api.events.interaction.command.SlashCommandInteractionEvent;
import net.dv8tion.jda.api.exceptions.ErrorHandler;
import net.dv8tion.jda.api.hooks.ListenerAdapter;
import net.dv8tion.jda.api.interactions.commands.OptionMapping;
import net.dv8tion.jda.api.interactions.commands.OptionType;
import net.dv8tion.jda.api.interactions.commands.build.Commands;
import net.dv8tion.jda.api.interactions.commands.build.OptionData;
import net.dv8tion.jda.api.requests.ErrorResponse;
import org.jspecify.annotations.NonNull;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import world.betterserver.server.service.minecraft.WhitelistService;

import java.util.List;
import java.util.concurrent.TimeUnit;

@Service
@RequiredArgsConstructor
public class WhitelistListener extends ListenerAdapter {

    private final WhitelistService whitelistService;

    @Value("${discord.guild-id}")
    private String guildId;

    private volatile Guild guild;

    @Override
    public void onGuildReady(@NonNull GuildReadyEvent event) {
        if (!event.getGuild().getId().equals(this.guildId)) return;
        this.guild = event.getGuild();

        this.guild.upsertCommand(Commands.slash("whitelist", "Get access to the Minecraft server")
                        .addOptions(
                                new OptionData(OptionType.STRING, "edition", "Which Minecraft you play", true)
                                        .addChoice("Java", "java")
                                        .addChoice("Bedrock (phone, console, Windows app)", "bedrock"),
                                new OptionData(OptionType.STRING, "username", "Your username or gamertag", true)
                        ))
                .queue();
        this.removeLeftMembers();
    }

    @Override
    public void onSlashCommandInteraction(SlashCommandInteractionEvent event) {
        if (!event.getName().equals("whitelist")) return;
        if (event.getGuild() == null || !event.getGuild().getId().equals(this.guildId)) return;

        boolean bedrock = "bedrock".equals(event.getOption("edition", OptionMapping::getAsString));
        String username = event.getOption("username", OptionMapping::getAsString);
        if (username == null) {
            throw new UsernameNotFoundException("Could not find user matching event " + event.getName());
        }

        //reply immediately then do work on another thread
        event.deferReply(true).queue();
        Thread.startVirtualThread(() -> event.getHook()
                .sendMessage(this.whitelistService.add(event.getUser().getId(), username, bedrock))
                .queue());
    }

    @Override
    public void onGuildMemberRemove(GuildMemberRemoveEvent event) {
        if (!event.getGuild().getId().equals(this.guildId)) return;
        Thread.startVirtualThread(() -> this.whitelistService.removeAll(event.getUser().getId()));
    }

    @Scheduled(fixedDelay = 1, timeUnit = TimeUnit.HOURS)
    public void removeLeftMembers() {
        if (this.guild == null) return;

        for (String id : this.whitelistService.registeredDiscordIds()) {
            this.guild.retrieveMemberById(id).queue(
                    member -> {},
                    new ErrorHandler().handle(
                            List.of(ErrorResponse.UNKNOWN_MESSAGE, ErrorResponse.UNKNOWN_USER),
                            error -> Thread.startVirtualThread(() -> this.whitelistService.removeAll(id))
                    )
            );
        }
    }
}
