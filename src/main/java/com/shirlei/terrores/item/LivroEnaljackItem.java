package com.shirlei.terrores.item;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.world.World;

public class LivroEnaljackItem extends Item {

    private static final Map<UUID, Integer> PROGRESS = new HashMap<>();

    private static final String[] LORE = new String[]{
            "Pagina 1 - Em 2014 existia um canal chamado Enaldinho. Toda terça as 3 da manha alguem gravava com ele.",
            "Pagina 2 - O ultimo video nunca foi publicado. Nele, ele aparece com a pele clara e sem boca.",
            "Pagina 3 - Os amigos dele disseram que ele comecou a ficar virado para tras mesmo quando olhava pra frente.",
            "Pagina 4 - Ele nao fala mais. So escreve no chat de quem esta sozinho no escuro.",
            "Pagina 5 - O pescoco cresceu. Os bracos tambem. Ele alcanca a janela do segundo andar.",
            "Pagina 6 - Quem leu as 7 paginas enterrou um livro no quintal. Ninguem achou o corpo.",
            "Pagina 7 - Ele nao quer matar voce. Ele quer que voce conte pra alguem. Boa sorte com a oitava que vem."
    };

    public LivroEnaljackItem(Settings settings) {
        super(settings);
    }

    @Override
    public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
        ItemStack stack = user.getStackInHand(hand);
        if (!world.isClient) {
            int index = PROGRESS.getOrDefault(user.getUuid(), 0);
            user.sendMessage(Text.literal("--- Livro do Enaljack " + (index + 1) + "/7 ---")
                    .formatted(Formatting.DARK_RED), false);
            user.sendMessage(Text.literal(LORE[index]).formatted(Formatting.GRAY), false);
            PROGRESS.put(user.getUuid(), (index + 1) % LORE.length);
            world.playSound(null, user.getX(), user.getY(), user.getZ(),
                    SoundEvents.ITEM_BOOK_PAGE_TURN, SoundCategory.PLAYERS, 1.0F, 1.0F);
        }
        return TypedActionResult.success(stack);
    }
}
