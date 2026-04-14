package xyz.lazuline;

import com.mojang.serialization.Lifecycle;
import com.simibubi.create.AllItems;
import com.simibubi.create.AllTags;
import com.simibubi.create.Create;
import com.simibubi.create.foundation.data.CreateRegistrate;
import com.simibubi.create.foundation.item.CombustibleItem;
import com.tterrag.registrate.builders.ItemBuilder;
import com.tterrag.registrate.util.entry.ItemEntry;
import net.minecraft.item.Item;
import net.minecraft.registry.MutableRegistry;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.tag.TagKey;
import net.minecraft.util.Identifier;
import net.minecraft.util.Rarity;
import xyz.lazuline.custom.BlazeCake;

import static com.simibubi.create.Create.REGISTRATE;

public class ModItems {

    public static final String MOD_ID = "uo-utils";


    //public static Item CREATIVE_BLAZE_CAKE =
            //CREATIVE_BLAZE_CAKE = Registry.register(Registries.ITEM, new Identifier(MOD_ID, "creative_blaze_cake"),
             //       new BlazeCake(new Item.Settings()));
    public static final ItemEntry<BlazeCake> TEST_BLAZE_CAKE = CreateRegistrate.create("test_blaze_cake")
            .tag(AllTags.AllItemTags.BLAZE_BURNER_FUEL_SPECIAL.tag, AllTags.AllItemTags.UPRIGHT_ON_BELT.tag)
            .onRegister(i -> i.setBurnTime(1))
            .register();


    public static void register() {


    }
   // public static Item TEST_TEST = s
    private static Item registerItem(String name, Item item){
        return Registry.register(Registries.ITEM, new Identifier("create", name), item);
    }

}
