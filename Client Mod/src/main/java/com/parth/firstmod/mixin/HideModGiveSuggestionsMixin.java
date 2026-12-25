
package com.parth.firstmod.mixin;

import java.util.concurrent.CompletableFuture;

import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;

import net.minecraft.commands.ParseContext;
import net.minecraft.commands.arguments.item.ItemArgument;
import net.minecraft.commands.suggestions.SuggestionContext;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ItemArgument.class)
public class HideModGiveSuggestionsMixin {

    @Inject(
            method = "listSuggestions",
            at = @At("RETURN"),
            cancellable = true
    )
    private void firstmod$hideModSuggestions(
            CommandContext<? extends SuggestionContext> context,
            SuggestionsBuilder builder,
            CallbackInfoReturnable<CompletableFuture<Suggestions>> cir
    ) {
        String input = context.getInput().trim();

        if (!input.startsWith("/give ")) {
            return;
        }

        cir.setReturnValue(
                cir.getReturnValue().thenApply(suggestions -> {
                    var filtered = suggestions.getList().stream()
                            .filter(suggestion ->
                                    !suggestion.getText().startsWith("firstmod:")
                            )
                            .toList();

                    return new Suggestions(
                            suggestions.getRange(),
                            filtered
                    );
                })
        );
    }
}
