import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;

public class GameTest {
    static void check(boolean condition, String message) { if (!condition) throw new AssertionError(message); }
    public static void main(String[] args) {
        Hero h = new Hero("Teste","Guerreiro","Espada",100,20,24,18);
        h.setState(new Poisoned(2));
        check(h.state().startTurn(h) && h.hp==95, "primeiro turno de veneno");
        check(h.state().startTurn(h) && h.hp==90 && h.state() instanceof Healthy, "fim do veneno");
        h.setState(new Stunned());
        check(!h.state().startTurn(h) && h.state() instanceof Healthy, "atordoamento dura um turno");
        h.hp=5; h.setState(new Poisoned(1)); check(!h.state().startTurn(h) && !h.alive(), "morte por veneno impede ação");
        EventBus bus=new EventBus(); Achievements achievements=new Achievements(); bus.subscribe(achievements);
        bus.publish(new GameEvent(GameEvent.Type.MONSTER_DEFEATED,"Goblin"));
        bus.publish(new GameEvent(GameEvent.Type.MONSTER_DEFEATED,"Orc"));
        bus.publish(new GameEvent(GameEvent.Type.GAME_WON,"Teste"));
        check(achievements.unlocked().size()==2, "conquistas únicas");
        ByteArrayOutputStream bytes=new ByteArrayOutputStream(); PrintStream original=System.out;
        try {
            System.setOut(new PrintStream(bytes,true,StandardCharsets.UTF_8));
            String input="Teste\n1\n" + "1\n".repeat(40);
            new Game(new Scanner(input), new Random(){ @Override public int nextInt(int bound) { return 99; }}).play();
        } finally { System.setOut(original); }
        String output=bytes.toString(StandardCharsets.UTF_8);
        check(output.contains("Goblin derrotado!") && output.contains("Orc derrotado!") && output.contains("VITÓRIA!"), "partida completa");
        check(output.contains("Matador de dragões"), "conquista na partida");
        System.out.println("Todos os testes passaram.");
    }
}
