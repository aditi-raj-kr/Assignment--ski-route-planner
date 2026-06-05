package kit.io;

import java.util.HashSet;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import kit.exception.InvalidParameterException;
import kit.model.Enums.Difficulty;
import kit.model.Enums.LiftType;
import kit.model.Enums.Surface;
import kit.model.Lift;
import kit.model.SkiArea;
import kit.model.SkiNode;
import kit.model.SkiSlope;

/**
 * Parses Mermaid-formatted ski area content into a {@link SkiArea} graph.
 *
 * <p>
 * The parser recognises three node types and one edge type:</p>
 * <ul>
 * <li>Transit lift: {@code id[[id&lt;br/&gt;TYPE;HH:MM;HH:MM;min;min]]}</li>
 * <li>Regular lift: {@code id[id&lt;br/&gt;TYPE;HH:MM;HH:MM;min;min]}</li>
 * <li>Slope: {@code id([id&lt;br/&gt;DIFF;SURF;m;m])}</li>
 * <li>Edge: {@code id --> id}</li>
 * </ul>
 *
 * <p>
 * All times in the returned {@link SkiArea} are stored in <em>seconds from
 * midnight</em>. Lift durations and queue times (given in minutes in the file)
 * are converted to seconds during parsing.</p>
 *
 * @author uiumq
 */
public final class SkiAreaParser {
    /**
     * Matches a transit lift definition using double square brackets. Groups:
     * 1=outer-id, 2=inner-id, 3=type, 4=start, 5=end, 6=duration-min,
     * 7=queue-min.
     */
    private static final Pattern TRANSIT_LIFT = Pattern.compile(
            "([a-zA-Z0-9_]+)\\[\\[([a-zA-Z0-9_]+) ?<br ?/>"
            + "([A-Z]+);(\\d{2}:\\d{2});(\\d{2}:\\d{2});"
            + "(\\d+);(\\d+)\\]\\]"
    );

    /**
     * Matches a regular (non-transit) lift definition using single brackets. A
     * negative lookahead {@code (?!\[)} ensures double-bracket transit
     * definitions are not also matched by this pattern. Groups: 1=outer-id,
     * 2=inner-id, 3=type, 4=start, 5=end, 6=duration-min, 7=queue-min.
     */
    private static final Pattern REGULAR_LIFT = Pattern.compile(
            "([a-zA-Z0-9_]+)\\[(?!\\[)([a-zA-Z0-9_]+) ?<br ?/>"
            + "([A-Z]+);(\\d{2}:\\d{2});(\\d{2}:\\d{2});"
            + "(\\d+);(\\d+)\\]"
    );

    /**
     * Matches a slope definition using round-and-square bracket notation.
     * Groups: 1=outer-id, 2=inner-id, 3=difficulty, 4=surface, 5=length-m,
     * 6=altitude-m.
     */
    private static final Pattern SLOPE = Pattern.compile(
            "([a-zA-Z0-9_]+)\\(\\[([a-zA-Z0-9_]+) ?<br ?/>"
            + "([A-Z]+);([A-Z]+);(-?\\d+);(-?\\d+)\\]\\)"
    );

    /**
     * Matches a directed edge declaration between two node identifiers. Groups: 1=from-id, 2=to-id.
     */
    private static final Pattern EDGE = Pattern.compile(
            "([a-zA-Z0-9_]+)\\s*-->\\s*([a-zA-Z0-9_]+)"
    );

    /**
     * Group index for the outer node identifier in lift/slope patterns.
     */
    private static final int GRP_ID = 1;

    /**
     * Group index for the inner node identifier in lift/slope patterns.
     */
    private static final int GRP_INNER_ID = 2;

    /**
     * Group index for lift type in lift patterns.
     */
    private static final int GRP_LIFT_TYPE = 3;

    /**
     * Group index for lift start time in lift patterns.
     */
    private static final int GRP_START = 4;

    /**
     * Group index for lift end time in lift patterns.
     */
    private static final int GRP_END = 5;

    /**
     * Group index for lift duration (minutes) in lift patterns.
     */
    private static final int GRP_DUR = 6;

    /**
     * Group index for lift queue time (minutes) in lift patterns.
     */
    private static final int GRP_QUEUE = 7;

    /**
     * Group index for slope difficulty in the slope pattern.
     */
    private static final int GRP_DIFF = 3;

    /**
     * Group index for slope surface in the slope pattern.
     */
    private static final int GRP_SURF = 4;

    /**
     * Group index for slope length in the slope pattern.
     */
    private static final int GRP_LEN = 5;

    /**
     * Group index for slope altitude difference in the slope pattern.
     */
    private static final int GRP_ALT = 6;

    /**
     * Exception message for utility class instantiation.
     */
    private static final String UTILITY_CLASS_MSG = "Utility class.";

    /**
     * Error message for invalid ski area structure.
     */
    private static final String MSG_INVALID_AREA = "ski area must have at least one transit station, "
            + "one slope, and be weakly connected.";

    /**
     * Prefix for lift ID mismatch error message.
     */
    private static final String MSG_LIFT_ID_MISMATCH_PREFIX = "lift id mismatch: outer=";

    /**
     * Infix for lift ID mismatch error message.
     */
    private static final String MSG_LIFT_ID_MISMATCH_INFIX = " inner=";

    /**
     * Error message for invalid lift time range.
     */
    private static final String MSG_LIFT_TIME_INVALID_RANGE = "lift start time must be before end time: ";

    /**
     * Prefix for slope ID mismatch error message.
     */
    private static final String MSG_SLOPE_ID_MISMATCH_PREFIX = "slope outer id does not match inner id: ";

    /**
     * Infix for slope ID mismatch error message.
     */
    private static final String MSG_SLOPE_ID_MISMATCH_INFIX = " vs ";

    /**
     * Minimum allowed slope length.
     */
    private static final int MIN_SLOPE_LENGTH = 0;

    /**
     * Error message for negative slope length.
     */
    private static final String MSG_NEGATIVE_SLOPE_LENGTH = "slope length must be non-negative: ";

    /**
     * Minimum allowed slope altitude.
     */
    private static final int MIN_SLOPE_ALTITUDE = 0;

    /**
     * Error message for negative slope altitude.
     */
    private static final String MSG_NEGATIVE_SLOPE_ALTITUDE = "slope altitude must be non-negative: ";

    /**
     * Group index for 'from' node ID in edge pattern.
     */
    private static final int GRP_EDGE_FROM = 1;

    /**
     * Group index for 'to' node ID in edge pattern.
     */
    private static final int GRP_EDGE_TO = 2;

    /**
     * Error message prefix for duplicate identifiers.
     */
    private static final String MSG_DUPLICATE_ID = "duplicate identifier: ";

    /**
     * Private constructor to prevent instantiation of this utility class.
     */
    private SkiAreaParser() {
        throw new UnsupportedOperationException(UTILITY_CLASS_MSG);
    }

    /**
     * Parses the given Mermaid-formatted content string into a validated
     * {@link SkiArea}.
     *
     * <p>
     * Parsing proceeds in four phases: transit lifts, regular lifts, slopes,
     * and edges. Duplicate node identifiers cause an immediate error. After all
     * nodes and edges are added, {@link SkiArea#isValid()} is called to verify
     * structural requirements (at least one transit station, at least one
     * slope, weak connectivity).</p>
     *
     * @param content the raw file content; must not be {@code null}.
     * @return a fully populated and valid {@link SkiArea}.
     * @throws InvalidParameterException if any identifier is duplicated, or if the area fails structural validation.
     */
    public static SkiArea parse(final String content)
            throws InvalidParameterException {
        final SkiArea area = new SkiArea();
        final Set<String> seenIds = new HashSet<>();

        parseLifts(content, area, seenIds, TRANSIT_LIFT, true);
        parseLifts(content, area, seenIds, REGULAR_LIFT, false);
        parseSlopes(content, area, seenIds);
        parseEdges(content, area);

        if (!area.isValid()) {
            throw new InvalidParameterException(MSG_INVALID_AREA);
        }
        return area;
    }

    /**
     * Scans {@code content} for lift definitions matching the given {@code pattern}
     * and adds them to {@code area}, registering each identifier in {@code seenIds}.
     *
     * @param content the raw file content.
     * @param area the area to populate.
     * @param seenIds set tracking all identifiers already parsed.
     * @param pattern the regex pattern to match.
     * @param isTransit true if the matched lifts are transit stations.
     * @throws InvalidParameterException if a duplicate identifier or invalid data is found.
     */
    private static void parseLifts(final String content, final SkiArea area,
            final Set<String> seenIds, final Pattern pattern, final boolean isTransit)
            throws InvalidParameterException {
        final Matcher m = pattern.matcher(content);
        while (m.find()) {
            final String id = m.group(GRP_ID);
            if (!id.equals(m.group(GRP_INNER_ID))) {
                throw new InvalidParameterException(
                        MSG_LIFT_ID_MISMATCH_PREFIX + id + MSG_LIFT_ID_MISMATCH_INFIX + m.group(GRP_INNER_ID));
            }
            checkDuplicate(id, seenIds);
            final LiftType type = AttributeParser.parseLiftType(m.group(GRP_LIFT_TYPE));
            final int startSec = AttributeParser.parseAndValidateTime(m.group(GRP_START));
            final int endSec = AttributeParser.parseAndValidateTime(m.group(GRP_END));
            if (startSec >= endSec) {
                throw new InvalidParameterException(MSG_LIFT_TIME_INVALID_RANGE + id);
            }
            final int durSec = Integer.parseInt(m.group(GRP_DUR))
                    * AttributeParser.SECONDS_PER_MINUTE;
            final int queueSec = Integer.parseInt(m.group(GRP_QUEUE))
                    * AttributeParser.SECONDS_PER_MINUTE;
            area.addNode(new Lift(id, type, startSec, endSec,
                    durSec, queueSec, isTransit));
        }
    }

    /**
     * Scans {@code content} for slope definitions and adds them to
     * {@code area}, registering each identifier in {@code seenIds}.
     *
     * @param content the raw file content.
     * @param area the area to populate.
     * @param seenIds set tracking all identifiers already parsed.
     * @throws InvalidParameterException if a duplicate identifier is found.
     */
    private static void parseSlopes(final String content,
            final SkiArea area, final Set<String> seenIds)
            throws InvalidParameterException {
        final Matcher m = SLOPE.matcher(content);
        while (m.find()) {
            final String outerId = m.group(GRP_ID);
            final String innerId = m.group(GRP_INNER_ID);
            if (!outerId.equals(innerId)) {
                throw new InvalidParameterException(
                        MSG_SLOPE_ID_MISMATCH_PREFIX
                        + outerId + MSG_SLOPE_ID_MISMATCH_INFIX + innerId);
            }
            checkDuplicate(outerId, seenIds);
            final Difficulty diff = AttributeParser.parseDifficulty(m.group(GRP_DIFF));
            final Surface surf = AttributeParser.parseSurface(m.group(GRP_SURF));
            final int len = Integer.parseInt(m.group(GRP_LEN));
            if (len < MIN_SLOPE_LENGTH) {
                throw new InvalidParameterException(MSG_NEGATIVE_SLOPE_LENGTH + outerId);
            }
            final int alt = Integer.parseInt(m.group(GRP_ALT));
            if (alt < MIN_SLOPE_ALTITUDE) {
                throw new InvalidParameterException(MSG_NEGATIVE_SLOPE_ALTITUDE + outerId);
            }
            area.addNode(new SkiSlope(outerId, diff, surf, len, alt));
        }
    }

    /**
     * Scans {@code content} for directed edge declarations and wires the
     * corresponding nodes in {@code area}. Edges referencing unknown node
     * identifiers are silently ignored.
     *
     * @param content the raw file content.
     * @param area the already-populated node graph.
     */
    private static void parseEdges(final String content, final SkiArea area) {
        final Matcher m = EDGE.matcher(content);
        while (m.find()) {
            final SkiNode from = area.getNode(m.group(GRP_EDGE_FROM));
            final SkiNode to = area.getNode(m.group(GRP_EDGE_TO));
            if (from != null && to != null
                    && !from.getOutgoing().contains(to)) {
                from.addNeighbour(to);
            }
        }
    }

    /**
     * Throws {@link InvalidParameterException} if {@code id} is already present
     * in {@code seenIds}; otherwise adds it.
     *
     * @param id the identifier to check.
     * @param seenIds the set of identifiers already encountered.
     * @throws InvalidParameterException if {@code id} is a duplicate.
     */
    private static void checkDuplicate(final String id,
            final Set<String> seenIds) throws InvalidParameterException {
        if (!seenIds.add(id)) {
            throw new InvalidParameterException(MSG_DUPLICATE_ID + id);
        }
    }
}