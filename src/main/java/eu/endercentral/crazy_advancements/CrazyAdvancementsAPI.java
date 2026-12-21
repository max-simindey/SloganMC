package eu.endercentral.crazy_advancements;

import com.google.gson.*;
import com.mojang.serialization.Codec;
import eu.endercentral.crazy_advancements.item.CustomItem;
import net.minecraft.advancements.Criterion;
import net.minecraft.advancements.CriterionTrigger;
import net.minecraft.advancements.CriterionTriggerInstance;
import net.minecraft.advancements.critereon.ImpossibleTrigger;
import net.minecraft.server.PlayerAdvancements;

import java.util.*;


public class CrazyAdvancementsAPI {
	
	public static final String API_NAMESPACE = "crazy_advancements";
	
	private static final Gson gson;
	private static final List<String> SELECTORS = Arrays.asList("@a", "@p", "@s", "@r");
	private static CrazyAdvancementsAPI instance;
	
	static {
		gson = new GsonBuilder().setFieldNamingPolicy(FieldNamingPolicy.LOWER_CASE_WITH_UNDERSCORES).create();
	}
	
	/**
	 * Criterion Instance for Internal Use
	 */
	public static final Criterion CRITERION = new Criterion(null, null);
	
//	private static AdvancementPacketReceiver packetReciever;
	private static HashMap<String, NameKey> activeTabs = new HashMap<>();
	
	private final List<CustomItem> customItems = new ArrayList<>();

}