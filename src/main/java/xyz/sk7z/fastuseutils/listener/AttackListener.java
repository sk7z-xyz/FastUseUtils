package xyz.sk7z.fastuseutils.listener;

import jp.minecraftuser.ecoframework.ListenerFrame;
import jp.minecraftuser.ecoframework.PluginFrame;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeInstance;
import org.bukkit.attribute.AttributeModifier;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import xyz.sk7z.fastuseutils.FastUseUtils;
import xyz.sk7z.fastuseutils.Lag;

import xyz.sk7z.fastuseutils.player_options.PlayerAttackOptions;

import java.util.UUID;


public class AttackListener extends ListenerFrame {
    //TPS低下時に攻撃速度へ掛ける補正の識別子
    private static final UUID MODIFIER_ID = UUID.fromString("5d0c6b0e-6f0a-4c39-9a53-0f6a3f1c7e24");
    private static final String MODIFIER_NAME = "fastuseutils_attack_speed";
    //倍率の上限(剣の攻撃速度 1.6 が 7.6 になる値)
    private static final double MAX_RATE = 4.75;

    private FastUseUtils plg;

    public AttackListener(PluginFrame plg_, String name_) {
        super(plg_, name_);
        plg = (FastUseUtils) plg_;
    }

    @EventHandler(priority = EventPriority.LOW)
    public void PlayerAttack(EntityDamageByEntityEvent event) {
        if (!(event.getDamager() instanceof Player)) {
            return;
        }
        Player player = (Player) event.getDamager();

        PlayerAttackOptions playerAttackOptions = plg.getPlayerValues(player).getPlayerAttackOptions();

        if (playerAttackOptions.isEnabled()) {
            /*
            武器の補正を含めた攻撃速度全体に､TPSの低下分(20/TPS)を掛ける
            TPS10のとき
             剣    1.6 -> 3.2
             メイス 0.6 -> 1.2
            */
            setAttackSpeedRate(player, 20 / Lag.getTPS());
        } else {
            setAttackSpeedRate(player, 1);
        }
    }

    @EventHandler(priority = EventPriority.LOW)
    public void playerJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();
        //旧バージョンが変更した基本値が保存されている場合があるため戻す
        player.getAttribute(Attribute.GENERIC_ATTACK_SPEED).setBaseValue(4);
        setAttackSpeedRate(player, 1);
    }


    @EventHandler(priority = EventPriority.LOW)
    public void playerQuit(PlayerQuitEvent event) {
        Player player = event.getPlayer();
        setAttackSpeedRate(player, 1);
    }

    /**
     * 攻撃速度の補正を外す
     *
     * @param player 対象プレイヤー
     */
    public static void resetAttackSpeed(Player player) {
        setAttackSpeedRate(player, 1);
    }

    /**
     * 攻撃速度の倍率を設定する
     *
     * @param player 対象プレイヤー
     * @param rate   倍率(1以下の場合は補正を外す)
     */
    private static void setAttackSpeedRate(Player player, double rate) {
        AttributeInstance attackSpeed = player.getAttribute(Attribute.GENERIC_ATTACK_SPEED);
        double amount = Math.min(rate, MAX_RATE) - 1;
        AttributeModifier modifier = new AttributeModifier(MODIFIER_ID, MODIFIER_NAME, amount, AttributeModifier.Operation.MULTIPLY_SCALAR_1);
        attackSpeed.removeModifier(modifier);
        if (amount > 0) {
            attackSpeed.addModifier(modifier);
        }
    }
}
