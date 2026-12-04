import java.util.*;

/** RPG de terminal inspirado em profangelodias/pdDragon. */
public class Main {
    public static void main(String[] args) {
        new Game(new Scanner(System.in), new Random()).play();
    }
}

interface CharacterState {
    String name();
    /** Aplica o efeito no início do turno; retorna se o herói pode agir. */
    boolean startTurn(Hero hero);
}
final class Healthy implements CharacterState {
    public String name() { return "Saudável"; }
    public boolean startTurn(Hero hero) { return true; }
}
final class Poisoned implements CharacterState {
    private int turns;
    Poisoned(int turns) { if (turns < 1) throw new IllegalArgumentException(); this.turns = turns; }
    public String name() { return "Envenenado (" + turns + " turnos)"; }
    public boolean startTurn(Hero hero) {
        hero.damage(5);
        System.out.println("Veneno causa 5 de dano.");
        if (--turns == 0) { hero.setState(new Healthy()); System.out.println("O veneno passou."); }
        return hero.alive();
    }
}
final class Stunned implements CharacterState {
    public String name() { return "Atordoado"; }
    public boolean startTurn(Hero hero) {
        System.out.println("Atordoado: você perde este turno.");
        hero.setState(new Healthy());
        return false;
    }
}

record GameEvent(Type type, String subject) {
    enum Type { MONSTER_DEFEATED, GAME_WON }
}
interface GameObserver { void onEvent(GameEvent event); }
final class EventBus {
    private final List<GameObserver> observers = new ArrayList<>();
    void subscribe(GameObserver observer) { observers.add(Objects.requireNonNull(observer)); }
    void publish(GameEvent event) { for (GameObserver observer : List.copyOf(observers)) observer.onEvent(event); }
}
final class Achievements implements GameObserver {
    private final Set<String> unlocked = new LinkedHashSet<>();
    public void onEvent(GameEvent event) {
        if (event.type() == GameEvent.Type.MONSTER_DEFEATED) unlock("Primeiro sangue");
        if (event.type() == GameEvent.Type.GAME_WON) unlock("Matador de dragões");
    }
    private void unlock(String name) {
        if (unlocked.add(name)) System.out.println("🏆 Conquista desbloqueada: " + name);
    }
    Set<String> unlocked() { return Set.copyOf(unlocked); }
}
final class Hero {
    final String name, heroClass, weapon;
    final int maxHp, maxMana, attack, magic;
    int hp, mana;
    private CharacterState state = new Healthy();
    Hero(String name, String heroClass, String weapon, int maxHp, int maxMana, int attack, int magic) {
        this.name=name; this.heroClass=heroClass; this.weapon=weapon; this.maxHp=maxHp;
        this.maxMana=maxMana; this.hp=maxHp; this.mana=maxMana; this.attack=attack; this.magic=magic;
    }
    boolean alive() { return hp > 0; }
    void damage(int amount) { hp = Math.max(0, hp - amount); }
    void heal(int amount) { hp = Math.min(maxHp, hp + amount); }
    void setState(CharacterState state) { this.state = Objects.requireNonNull(state); }
    CharacterState state() { return state; }
    void rest() { heal(30); mana = Math.min(maxMana, mana + 10); setState(new Healthy()); }
}
final class Monster {
    final String name; final int attack; int hp;
    Monster(String name, int hp, int attack) { this.name=name; this.hp=hp; this.attack=attack; }
    boolean alive() { return hp > 0; }
    void damage(int amount) { hp = Math.max(0, hp - amount); }
}
final class Game {
    private final Scanner input; private final Random random; private final EventBus events = new EventBus();
    Game(Scanner input, Random random) { this.input=input; this.random=random; events.subscribe(new Achievements()); }
    void play() {
        System.out.println("=== DESIGN PARTNER & DRAGONS ===");
        System.out.print("Nome do herói: ");
        if (!input.hasNextLine()) { System.out.println("Entrada encerrada."); return; }
        String name=input.nextLine().trim(); if (name.isEmpty()) name="Herói";
        System.out.println("Classe: 1-Guerreiro | 2-Mago | 3-Paladino | 4-Arqueiro");
        Integer option=choice(1,4); if (option == null) return;
        Hero hero = switch(option) {
            case 1 -> new Hero(name,"Guerreiro","Espada de Ferro",100,20,24,18);
            case 2 -> new Hero(name,"Mago","Cajado de Aprendiz",60,80,10,30);
            case 3 -> new Hero(name,"Paladino","Martelo de Guerra",85,40,19,22);
            default -> new Hero(name,"Arqueiro","Arco Longo",80,40,20,20);
        };
        System.out.printf("%s, %s, empunha %s.%n",hero.name,hero.heroClass,hero.weapon);
        Monster[] monsters={new Monster("Goblin",35,8),new Monster("Orc",60,12),new Monster("Dragão Arquitetural",120,18)};
        for (int floor=0; floor<monsters.length; floor++) {
            Monster monster=monsters[floor];
            System.out.printf("%nAndar %d: %s aparece!%n",floor+1,monster.name);
            while (hero.alive() && monster.alive()) {
                System.out.printf("%s: %d/%d HP, %d/%d MP, %s | %s: %d HP%n",hero.name,hero.hp,hero.maxHp,hero.mana,hero.maxMana,hero.state().name(),monster.name,monster.hp);
                boolean canAct=hero.state().startTurn(hero);
                if (!hero.alive()) break;
                if (canAct) {
                    System.out.println("1-Ataque físico | 2-Magia (10 MP) | 3-Defesa (+15 HP)");
                    Integer action=choice(1,3); if (action == null) return;
                    if (action==1) { monster.damage(hero.attack); System.out.println("Ataque causa " + hero.attack + " de dano."); }
                    else if (action==2) {
                        if (hero.mana>=10) { hero.mana-=10; monster.damage(hero.magic); System.out.println("Magia causa " + hero.magic + " de dano."); }
                        else System.out.println("Mana insuficiente: turno perdido.");
                    } else { int before=hero.hp; hero.heal(15); System.out.println("Recuperou " + (hero.hp-before) + " HP."); }
                }
                if (monster.alive()) {
                    hero.damage(monster.attack); System.out.println(monster.name + " causa " + monster.attack + " de dano.");
                    if (hero.alive() && random.nextInt(100)<25) {
                        hero.setState(floor == 1 ? new Stunned() : new Poisoned(floor == 0 ? 3 : 2));
                        System.out.println("Efeito aplicado: " + hero.state().name());
                    }
                }
            }
            if (!hero.alive()) { System.out.println("GAME OVER no andar " + (floor+1) + "."); return; }
            System.out.println(monster.name + " derrotado!");
            events.publish(new GameEvent(GameEvent.Type.MONSTER_DEFEATED,monster.name));
            if (floor<monsters.length-1) { hero.rest(); System.out.println("Descanso: +30 HP, +10 MP e efeitos removidos (limitados ao máximo)."); }
        }
        events.publish(new GameEvent(GameEvent.Type.GAME_WON,hero.name));
        System.out.println("VITÓRIA! A masmorra foi conquistada.");
    }
    private Integer choice(int min,int max) {
        while (input.hasNextLine()) {
            String line=input.nextLine().trim();
            try { int value=Integer.parseInt(line); if (value>=min && value<=max) return value; }
            catch (NumberFormatException ignored) { }
            System.out.print("Escolha inválida. Digite uma opção de " + min + " a " + max + ": ");
        }
        System.out.println("Entrada encerrada."); return null;
    }
}
