package hu.rushhour.persistence;

import hu.rushhour.domain.Board;
import hu.rushhour.domain.Direction;
import hu.rushhour.domain.Orientation;
import hu.rushhour.domain.Player;
import hu.rushhour.domain.Position;
import hu.rushhour.domain.Vehicle;
import hu.rushhour.service.GameSession;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;
import javax.xml.XMLConstants;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import javax.xml.transform.OutputKeys;
import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerException;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;
import org.xml.sax.SAXException;
import org.xml.sax.helpers.DefaultHandler;

/** Stores a game as an XML document using the JDK's own DOM support. */
public final class XmlGameStore implements GameStore {

    private final Path file;

    /**
     * Creates a store.
     *
     * @param file the save file
     */
    public XmlGameStore(Path file) {
        this.file = file;
    }

    @Override
    public void save(GameSession session) throws IOException {
        try {
            Document doc = DocumentBuilderFactory.newInstance().newDocumentBuilder().newDocument();
            Board board = session.board();
            Element root = doc.createElement("game");
            root.setAttribute("rows", String.valueOf(board.rows()));
            root.setAttribute("cols", String.valueOf(board.cols()));
            root.setAttribute("turn", String.valueOf(session.currentIndex()));
            doc.appendChild(root);

            Element players = append(doc, root, "players");
            for (Player player : session.players()) {
                Element e = append(doc, players, "player");
                e.setAttribute("name", player.name());
                e.setAttribute("hero", String.valueOf(player.heroId()));
                e.setAttribute("human", String.valueOf(player.human()));
            }
            Element exits = append(doc, root, "exits");
            for (Map.Entry<Character, Direction> exit : new TreeMap<>(board.exits()).entrySet()) {
                Element e = append(doc, exits, "exit");
                e.setAttribute("hero", String.valueOf(exit.getKey()));
                e.setAttribute("direction", exit.getValue().name());
            }
            Element vehicles = append(doc, root, "vehicles");
            for (Vehicle vehicle : board.vehicles()) {
                Element e = append(doc, vehicles, "vehicle");
                e.setAttribute("id", String.valueOf(vehicle.id()));
                e.setAttribute("row", String.valueOf(vehicle.origin().row()));
                e.setAttribute("col", String.valueOf(vehicle.origin().col()));
                e.setAttribute("length", String.valueOf(vehicle.length()));
                e.setAttribute("orientation", vehicle.orientation().name());
            }
            write(doc);
        } catch (ParserConfigurationException | TransformerException e) {
            throw new IOException("Cannot save the game: " + e.getMessage(), e);
        }
    }

    private static Element append(Document doc, Element parent, String name) {
        Element child = doc.createElement(name);
        parent.appendChild(child);
        return child;
    }

    private void write(Document doc) throws IOException, TransformerException {
        Path parent = file.toAbsolutePath().getParent();
        if (parent != null) {
            Files.createDirectories(parent);
        }
        Transformer transformer = TransformerFactory.newInstance().newTransformer();
        transformer.setOutputProperty(OutputKeys.INDENT, "yes");
        try (OutputStream out = Files.newOutputStream(file)) {
            transformer.transform(new DOMSource(doc), new StreamResult(out));
        }
    }

    @Override
    public Optional<GameSession> load() throws IOException {
        if (!Files.isRegularFile(file)) {
            return Optional.empty();
        }
        try (InputStream in = Files.newInputStream(file)) {
            Element root = parser().parse(in).getDocumentElement();
            int rows = Integer.parseInt(root.getAttribute("rows"));
            int cols = Integer.parseInt(root.getAttribute("cols"));
            int turn = Integer.parseInt(root.getAttribute("turn"));

            List<Player> players = new ArrayList<>();
            for (Element e : elements(root, "player")) {
                players.add(new Player(e.getAttribute("name"), e.getAttribute("hero").charAt(0),
                        Boolean.parseBoolean(e.getAttribute("human"))));
            }
            Map<Character, Direction> exits = new TreeMap<>();
            for (Element e : elements(root, "exit")) {
                exits.put(e.getAttribute("hero").charAt(0), Direction.valueOf(e.getAttribute("direction")));
            }
            List<Vehicle> vehicles = new ArrayList<>();
            for (Element e : elements(root, "vehicle")) {
                vehicles.add(new Vehicle(e.getAttribute("id").charAt(0),
                        new Position(Integer.parseInt(e.getAttribute("row")),
                                Integer.parseInt(e.getAttribute("col"))),
                        Integer.parseInt(e.getAttribute("length")),
                        Orientation.valueOf(e.getAttribute("orientation"))));
            }
            return Optional.of(new GameSession(new Board(rows, cols, vehicles, exits), players, turn));
        } catch (SAXException | ParserConfigurationException | IllegalArgumentException
                 | IndexOutOfBoundsException e) {
            throw new IOException("The saved game is invalid: " + e.getMessage(), e);
        }
    }

    private static DocumentBuilder parser() throws ParserConfigurationException {
        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
        factory.setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true);
        factory.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
        DocumentBuilder builder = factory.newDocumentBuilder();
        builder.setErrorHandler(new DefaultHandler());
        return builder;
    }

    private static List<Element> elements(Element root, String tag) {
        NodeList nodes = root.getElementsByTagName(tag);
        List<Element> result = new ArrayList<>(nodes.getLength());
        for (int i = 0; i < nodes.getLength(); i++) {
            result.add((Element) nodes.item(i));
        }
        return result;
    }
}
