package kare.betterspawners;

import net.kyori.adventure.inventory.Book;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextDecoration;

import java.util.ArrayList;
import java.util.List;

public class HelpBookGenerator {

    public static Book genHelpBook() {
        Component pageOne = Component.text("  BetterSpawners").decorate(TextDecoration.BOLD).decorate(TextDecoration.ITALIC)
                .toBuilder()
                .append(Component.text("\n\nThis plugin adds a way for players to make spawners, upgrade them and set which mob to spawn.\n" + "\n" +
                        "It adds multiple new items as well as repurposes some vanilla ones.")
                        .decoration(TextDecoration.BOLD, false)
                        .decoration(TextDecoration.ITALIC, false))
                .build();

        var spawners = "      SPAWNERS";

        Component pageTwo = Component.text(spawners)
                .decorate(TextDecoration.BOLD)
                .toBuilder()
                .append(Component.text("\n\nEvery time a player breaks a naturally generated spawner they will get a ")
                        .decoration(TextDecoration.BOLD, false)
                        .decoration(TextDecoration.ITALIC, false)
                        .append(Component.text("Spawner Shard").decorate(TextDecoration.ITALIC))
                        .append(Component.text(" which is used in the crafting of spawners.\n")
                                .decoration(TextDecoration.BOLD, false)
                                .decoration(TextDecoration.ITALIC, false)
                        )
                ).build();

        Component pageThree = Component.text(spawners)
                .decorate(TextDecoration.BOLD)
                .toBuilder()
                .append(Component.text("\n\nThe recipe for a spawner is the same shape as a chest, using at least one ")
                        .decoration(TextDecoration.BOLD, false)
                        .decoration(TextDecoration.ITALIC, false)
                        .append(Component.text("Spawner Shard").decorate(TextDecoration.ITALIC))
                        .append(Component.text(" with the rest of the slots being filled with ")
                                .decoration(TextDecoration.BOLD, false)
                                .decoration(TextDecoration.ITALIC, false)
                        )
                        .append(Component.text("Replica Shard").decorate(TextDecoration.ITALIC))
                        .append(Component.text(".\nThe more ")
                                .decoration(TextDecoration.BOLD, false)
                                .decoration(TextDecoration.ITALIC, false)
                        )
                        .append(Component.text("Spawner Shards").decorate(TextDecoration.ITALIC))
                        .append(Component.text(" used, the higher level the spawner.")
                                .decoration(TextDecoration.BOLD, false)
                                .decoration(TextDecoration.ITALIC, false)
                        )
                ).build();

        Component pageThreePointFive = Component.text(spawners)
                .decorate(TextDecoration.BOLD)
                .toBuilder()
                .append(Component.text("\n\nA spawner at level 1 is much worse than a normal spawner.\n")
                        .decoration(TextDecoration.BOLD, false)
                        .decoration(TextDecoration.ITALIC, false)
                        .append(Component.text("It spawns only 1 mob in twice the time.\n")
                                .decoration(TextDecoration.BOLD, false)
                                .decoration(TextDecoration.ITALIC, false)
                        )
                        .append(Component.text("It can be activated from half as far away (8 blocks).\n")
                                .decoration(TextDecoration.BOLD, false)
                                .decoration(TextDecoration.ITALIC, false)
                        )
                        .append(Component.text("A level 4 is equivalent to a normal spawner.")
                                .decoration(TextDecoration.BOLD, false)
                                .decoration(TextDecoration.ITALIC, false)
                        )
                ).build();


        Component pageFour = Component.text(spawners)
                .decorate(TextDecoration.BOLD)
                .toBuilder()
                .append(Component.text("\n\nA spawner at level 8 is considered fully upgraded.\n")
                        .decoration(TextDecoration.BOLD, false)
                        .decoration(TextDecoration.ITALIC, false)
                        .append(Component.text("It spawns mobs in half the time of a normal spawner.\n")
                                .decoration(TextDecoration.BOLD, false)
                                .decoration(TextDecoration.ITALIC, false)
                        )
                        .append(Component.text("It spawns twice as many mobs.\n")
                                .decoration(TextDecoration.BOLD, false)
                                .decoration(TextDecoration.ITALIC, false)
                        )
                        .append(Component.text("It can be activated from twice as far away (32 blocks).")
                                .decoration(TextDecoration.BOLD, false)
                                .decoration(TextDecoration.ITALIC, false)
                        )
                ).build();

        Component pageFive = Component.text(spawners)
                .decorate(TextDecoration.BOLD)
                .toBuilder()
                .append(Component.text("\n\nYour recipe book should contain the recipe for the \n")
                        .decoration(TextDecoration.BOLD, false)
                        .decoration(TextDecoration.ITALIC, false)
                        .append(Component.text("Replica Shard").decorate(TextDecoration.ITALIC))
                        .append(Component.text(".\n\nIn general, items that written in italics can be found in the recipe book.\n")
                                .decoration(TextDecoration.BOLD, false)
                                .decoration(TextDecoration.ITALIC, false)
                        )
                        .append(Component.text("The only exception is the Spawner due to technical limitations.")
                                .decoration(TextDecoration.BOLD, false)
                                .decoration(TextDecoration.ITALIC, false)
                        )
                ).build();

        var eggs = "    SPAWN EGGS";

        var creationAltar = "Egg Creation Altar";
        Component pageSix = Component.text(eggs)
                .decorate(TextDecoration.BOLD)
                .toBuilder()
                .append(Component.text("\n\nTo collect the Spawn Eggs necessary to for setting the mob to be spawned")
                        .decoration(TextDecoration.BOLD, false)
                        .decoration(TextDecoration.ITALIC, false)
                        .append(Component.text(" you need to make an ")
                                .decoration(TextDecoration.BOLD, false)
                                .decoration(TextDecoration.ITALIC, false)
                        )
                        .append(Component.text(creationAltar).decorate(TextDecoration.ITALIC))
                        .append(Component.text(".\nIt requires a Dragon Egg to be placed on top.\n")
                                .decoration(TextDecoration.BOLD, false)
                                .decoration(TextDecoration.ITALIC, false)
                        )
                        .append(Component.text("If you do not own the Dragon Egg, you can use a ")
                                .decoration(TextDecoration.BOLD, false)
                                .decoration(TextDecoration.ITALIC, false)
                        )
                        .append(Component.text("Replica Egg").decorate(TextDecoration.ITALIC))
                        .append(Component.text(".")
                                .decoration(TextDecoration.BOLD, false)
                                .decoration(TextDecoration.ITALIC, false)
                        )
                ).build();

        var altar = "    ALTAR USAGE";

        Component pageSeven = Component.text(altar)
                .decorate(TextDecoration.BOLD)
                .toBuilder()
                .append(Component.text("\n\nTo generate a Spawn Egg, by default, 100 kills are required.\n")
                        .decoration(TextDecoration.BOLD, false)
                        .decoration(TextDecoration.ITALIC, false)
                        .append(Component.text("Right click the altar once a mob in the allowed list is nearby to mark them for sacrifice.\n\n")
                                .decoration(TextDecoration.BOLD, false)
                                .decoration(TextDecoration.ITALIC, false)
                        ).append(Component.text("A marked mob will glow and cease moving and attacking.\n")
                                .decoration(TextDecoration.BOLD, false)
                                .decoration(TextDecoration.ITALIC, false)
                        )
                ).build();

        Component pageSevenPointFive = Component.text(altar)
                .decorate(TextDecoration.BOLD)
                .toBuilder()
                .append(Component.text("\n\nShift right-click the ")
                        .decoration(TextDecoration.BOLD, false)
                        .decoration(TextDecoration.ITALIC, false)
                        .append(Component.text(creationAltar).decorate(TextDecoration.ITALIC))
                        .append(Component.text(", to track your progress.\n\n")
                                .decoration(TextDecoration.BOLD, false)
                                .decoration(TextDecoration.ITALIC, false)
                        )
                        .append(Component.text("Breaking the ")
                                .decoration(TextDecoration.BOLD, false)
                                .decoration(TextDecoration.ITALIC, false)
                        )
                        .append(Component.text(creationAltar).decorate(TextDecoration.ITALIC))
                        .append(Component.text(" will reset your progress.")
                                .decoration(TextDecoration.BOLD, false)
                                .decoration(TextDecoration.ITALIC, false)
                        )
                )
                .build();

        Component pageEight = Component.text(altar)
                .decorate(TextDecoration.BOLD)
                .toBuilder()
                .append(Component.text("\n\nThere is a way to lower the kill requirements.\n")
                        .decoration(TextDecoration.BOLD, false)
                        .decoration(TextDecoration.ITALIC, false)
                        .append(Component.text("Using a ")
                                .decoration(TextDecoration.BOLD, false)
                                .decoration(TextDecoration.ITALIC, false)
                        )
                        .append(Component.text("Mob Matrix").decorate(TextDecoration.ITALIC))
                        .append(Component.text(" on the ")
                                .decoration(TextDecoration.BOLD, false)
                                .decoration(TextDecoration.ITALIC, false)

                        )
                        .append(Component.text(creationAltar).decorate(TextDecoration.ITALIC))
                        .append(Component.text(" will lower them based on the tier.\n")
                                .decoration(TextDecoration.BOLD, false)
                                .decoration(TextDecoration.ITALIC, false)
                        )
                        .append(Component.text("The real Dragon Egg will divide requirements based on the multiplier shown.")
                                .decoration(TextDecoration.BOLD, false)
                                .decoration(TextDecoration.ITALIC, false)
                        )
                ).build();

        var allowed = "   ALLOWED MOBS";

        Component pageNine = Component.text(allowed)
                .decorate(TextDecoration.BOLD)
                .toBuilder()
                .append(Component.text("\n\nPassive:\n\n")
                        .decoration(TextDecoration.BOLD, false)
                        .decoration(TextDecoration.ITALIC, false)
                        .append(Component.text("Chicken\n" +
                                "Cow\n" +
                                "Glow Squid\n" +
                                "Pig\n" +
                                "Rabbit\n" +
                                "Sheep\n" +
                                "Squid\n" +
                                "Snow Golem")
                                .decoration(TextDecoration.BOLD, false)
                                .decoration(TextDecoration.ITALIC, false)
                        )
                ).build();

        Component pageTen = Component.text(allowed)
                .decorate(TextDecoration.BOLD)
                .toBuilder()
                .append(Component.text("\n\nAggressive:\n\n")
                        .decoration(TextDecoration.BOLD, false)
                        .decoration(TextDecoration.ITALIC, false)
                        .append(Component.text("Blaze (Nether Only)\n" +
                                "Creeper\n" +
                                "Drowned\n" +
                                "Ghast\n" +
                                "Husk\n" +
                                "MagmaCube\n" +
                                "Skeleton\n" +
                                "Spider")
                                .decoration(TextDecoration.BOLD, false)
                                .decoration(TextDecoration.ITALIC, false)
                        )
                ).build();

        Component pageEleven = Component.text(allowed)
                .decorate(TextDecoration.BOLD)
                .toBuilder()
                .append(Component.text("\n\nAggressive:\n\n")
                        .decoration(TextDecoration.BOLD, false)
                        .decoration(TextDecoration.ITALIC, false)
                        .append(Component.text(
                                "Stray\n" +
                                "Warden\n" +
                                "Zombie")
                                .decoration(TextDecoration.BOLD, false)
                                .decoration(TextDecoration.ITALIC, false)
                        )
                ).build();

        List<Component> pages = new ArrayList<>();
        pages.add(pageOne);
        pages.add(pageTwo);
        pages.add(pageThree);
        pages.add(pageThreePointFive);
        pages.add(pageFour);
        pages.add(pageFive);
        pages.add(pageSix);
        pages.add(pageSeven);
        pages.add(pageSevenPointFive);
        pages.add(pageEight);
        pages.add(pageNine);
        pages.add(pageTen);
        pages.add(pageEleven);

        return Book.book(Component.text("BetterSpawners"), Component.text("Kare"), pages);
    }
}
