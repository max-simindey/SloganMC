package ru.themixray.mainplugin.commands;

import org.bukkit.Bukkit;
import org.bukkit.command.*;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import ru.themixray.mainplugin.util.LegacyColor;
import ru.themixray.mainplugin.util.errorUsage;

import java.util.ArrayList;
import java.util.List;

import static ru.themixray.mainplugin.util.SendLog.*;

public class HowToCommand implements CommandExecutor, TabCompleter {
    public boolean onCommand(CommandSender sender,
                             Command command,
                             String alias,
                             String[] args) {
        try {
            if (sender instanceof Player) {
                Player player = (Player) sender;
                if (args.length >= 1) {
                    if (player.getWorld().getName().startsWith("world")) {
                        if (args[0].equals("заприватить")) {
                            player.chat("/zone help");
                        } else if (args[0].equals("создать")) {
                            if (args[1].equals("варп")) {
                                sendNumElem(player,1,"Чтобы создать варп (20М):");
                                sendList(player,"/place set <варп>");
                                sendNumElem(player,2,"Чтобы телепортироваться на вврп (1М):");
                                sendList(player,"/place tp <варп>");
                            } else if (args[1].equals("дом")) {
                                sendNumElem(player,1,"Чтобы создать дом (20М):");
                                sendList(player,"/place set <дом> home");
                                sendNumElem(player,2,"Чтобы телепортироваться домой (1М):");
                                sendList(player,"/place tp <дом>");
                            }
                        } else if (args[0].equals("телепортироваться")) {
                            if (args[1].equals("к")) {
                                if (args[2].equals("игроку")) {
                                    player.chat("/help call");
                                }
                            } else if (args[1].equals("на")) {
                                if (args[2].equals("спавн")) {
                                    player.chat("/help spawn");
                                }
                            }
                        }
                    } else if (player.getWorld().getName().endsWith("hub")) {
                        if (args[0].equals("поменять")) {
                            if (args[1].equals("время")) {
                                sendNumElem(player,1,"Зайди любым способом в менюшку");
                                sendNumElem(player,2,"Нажми на настройку времени");
                                sendNumElem(player,3,"Готово!");
                            }
                        } else if (args[0].equals("получить")) {
                            if (args[1].equals("шляпу")) {
                                sendNumElem(player,1,"Купить/выпросить SG+");
                                sendNumElem(player,2,"Зайди любым способом в менюшку");
                                sendNumElem(player,3,"Нажми на "+focus("Экономику и донат"));
                                sendNumElem(player,4,"Нажми на "+focus("Меню SG+"));
                                sendNumElem(player,5,"Нажми на "+focus("Шляпы"));
                                sendNumElem(player,6,"Готово!");
                            } else if (args[1].equals("партиклы")) {
                                sendNumElem(player,1,"Купить/выпросить SG+");
                                sendNumElem(player,2,"Зайди любым способом в менюшку");
                                sendNumElem(player,3,"Нажми на "+focus("Экономику и донат"));
                                sendNumElem(player,4,"Нажми на "+focus("Меню SG+"));
                                sendNumElem(player,5,"Нажми на "+focus("Партиклы"));
                                sendNumElem(player,6,"Готово!");
                            }
                        }
                    }
                    if (args[0].equals("заработать")) {
                        if (args[1].equals("монеты")) {
                            sendNumElem(player,1,"Самый древний способ:");
                            sendList(player,"Копай золото");
                            sendList(player, LegacyColor.GRAY +">"+ LegacyColor.WHITE +" переплавь золото");
                            sendList(player, LegacyColor.GRAY +">"+ LegacyColor.WHITE +" получай монетный слиток (зачар слиток)");
                            sendList(player, LegacyColor.GRAY +">"+ LegacyColor.WHITE +" /пополнить (возьми в руку слиток)");
                            sendNumElem(player,2,"Ищи пасхалки в хабах");
                            sendNumElem(player,3,"Проходи уровни на паркуре");
                            sendNumElem(player,4,"Собирай бутылки в хабе и продавай скупщику");
                            sendNumElem(player,5,"Лови рыбу в хабе и продавай рыбаку");
                            sendNumElem(player,6,"Выполняй квесты от квестера");
                        }
                    } else if (args[0].equals("вызвать")) {
                        if (args[1].equals("меню")) {
                            if (args[2].equals("если")) {
                                if (args[3].equals("её")) {
                                    if (args[4].equals("нет")) {
                                        player.chat("/help menu");
                                    }
                                }
                            }
                        }
                    } else if (args[0].equals("телепортироваться")) {
                        if (args[1].equals("в")) {
                            if (args[2].equals("хаб")) {
                                player.chat("/help hub");
                            }
                        }
                    } else if (args[0].equals("узнать")) {
                        if (args[1].equals("о")) {
                            if (args[2].equals("других")) {
                                if (args[3].equals("командах")) {
                                    player.chat("/help");
                                }
                            }
                        }
                    } else if (args[0].equals("положить")) {
                        if (args[1].equals("монеты")) {
                            if (args[2].equals("на")) {
                                if (args[3].equals("счет")) {
                                    player.chat("/help replenish");
                                }
                            }
                        }
                    } else if (args[0].equals("снять")) {
                        if (args[1].equals("монеты")) {
                            if (args[2].equals("со")) {
                                if (args[3].equals("счета")) {
                                    player.chat("/help withdraw");
                                }
                            }
                        }
                    } else if (args[0].equals("отправлять")) {
                        if (args[1].equals("смайлики")) {
                            sendNumElem(player,1,"Напиши команду /эмодзи чтобы найти эмодзи");
                            sendNumElem(player,2,"Зажми Shift и кликни на эмодзи мышкой");
                            sendNumElem(player,3,"Отправь сообщение, готово!");
                        }
                    }
                } else {
                    sendSuccess(player,"Все возможные вопросы:");
                    sendDotElem(player,"Только на выживании:");
                    sendList(player," /как заприватить");
                    sendList(player," /как создать варп");
                    sendList(player," /как создать дом");
                    sendList(player," /как телепортироваться к игроку");
                    sendList(player," /как телепортироваться на спавн");
                    sendDotElem(player,"Только в хабах:");
                    sendList(player," /как поменять время");
                    sendList(player," /как получить партиклы");
                    sendList(player," /как получить шляпу");
                    sendDotElem(player,"/как вызвать меню если её нет");
                    sendDotElem(player,"/как телепортироваться в хаб");
                    sendDotElem(player,"/как узнать о других командах");
                    sendDotElem(player,"/как заработать монеты");
                    sendDotElem(player,"/как положить монеты на счет");
                    sendDotElem(player,"/как снять монеты со счета");
                    sendDotElem(player,"/как отправлять смайлики");
                }
                return true;
            }
        } catch (Exception e) {}
        errorUsage.send(command,sender);
        return true;
    }

    public HowToCommand(JavaPlugin plugin) {
        PluginCommand cmd = plugin.getCommand("howto");
        cmd.setTabCompleter(this); cmd.setExecutor(this);
    }
    public HowToCommand() {
        this((JavaPlugin)Bukkit.getPluginManager().getPlugins()[0]);
    }

    public List<String> onTabComplete(CommandSender sender,
                                      Command command,
                                      String alias,
                                      String[] args) {
        try {
            List<String> completers = new ArrayList<>();

            if (args[0].equals("")) {
                if (((Player)sender).getWorld().getName().startsWith("world")) {
                    completers.add("заприватить");
                    completers.add("создать варп");
                    completers.add("создать дом");
                    completers.add("телепортироваться к игроку");
                    completers.add("телепортироваться на спавн");
                }
                if (((Player)sender).getWorld().getName().endsWith("hub")) {
                    completers.add("поменять время");
                    completers.add("получить шляпу");
                    completers.add("получить партиклы");
                }
                completers.add("вызвать меню если её нет");
                completers.add("телепортироваться в хаб");
                completers.add("заработать монеты");
                completers.add("узнать о других командах");
                completers.add("положить монеты на счет");
                completers.add("снять монеты со счета");
                completers.add("отправлять смайлики");
            }

            return completers;
        } catch (Exception e) {}
        return new ArrayList<>();
    }
}
