package core;

import edu.princeton.cs.algs4.Out;
import tileengine.TETile;
import tileengine.Tileset;

import java.util.HashSet;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashMap;
import java.util.Map;
import java.util.Random;

public class World {
    private final int worldWidth;
    private final int worldHeight;
    private final long seed;
    private final Random random;
    private final TETile[][] tiles;
    private int playerX;
    private int playerY;
    private static final TETile BACKGROUND = Tileset.WATER;
    private static final TETile FLOOR = Tileset.GRASS;
    private static final TETile WALL = Tileset.TREE;

    private static final int MIN_ROOM_WIDTH = 5;
    private static final int MAX_ROOM_WIDTH = 10;
    private static final int MIN_ROOM_HEIGHT = 4;
    private static final int MAX_ROOM_HEIGHT = 8;
    private static final int MIN_HALLWAY_LENGTH = 6;
    private static final int MAX_HALLWAY_LENGTH = 8;
    private static final int FAIL_LIMIT = 10;

    public World(int width, int height, long seed) {
        this.worldWidth = width;
        this.worldHeight = height;
        this.seed = seed;
        this.random = new Random(seed);
        this.tiles = new TETile[worldWidth][worldHeight];

        generate();
        tiles[playerX][playerY] = Tileset.AVATAR;
    }

    public World(int width, int height, long seed, int playerX, int playerY) {
        this.worldWidth = width;
        this.worldHeight = height;
        this.seed = seed;
        this.random = new Random(seed);
        this.tiles = new TETile[worldWidth][worldHeight];

        generate();
        this.playerX = playerX;
        this.playerY = playerY;
        tiles[playerX][playerY] = Tileset.AVATAR;
    }

    public void movePlayer(char c) {
        cleanPathAndTarget();
        int nextX = playerX;
        int nextY = playerY;

        switch (c) {
            case 'w':
                nextY += 1;
                break;
            case 'a':
                nextX -= 1;
                break;
            case 's':
                nextY -= 1;
                break;
            case 'd':
                nextX += 1;
                break;
            default:
                break;
        }
        if (tiles[nextX][nextY] == FLOOR) {
            tiles[playerX][playerY] = FLOOR;
            playerX = nextX;
            playerY = nextY;
            tiles[playerX][playerY] = Tileset.AVATAR;
        }
    }

    public boolean autoMovePlayer() {
        if (tiles[playerX][playerY + 1] == Tileset.PATH || tiles[playerX][playerY + 1] == Tileset.TARGET) {
            tiles[playerX][playerY] = FLOOR;
            playerY += 1;
            tiles[playerX][playerY] = Tileset.AVATAR;
            return true;
        } else if (tiles[playerX][playerY - 1] == Tileset.PATH || tiles[playerX][playerY - 1] == Tileset.TARGET) {
            tiles[playerX][playerY] = FLOOR;
            playerY -= 1;
            tiles[playerX][playerY] = Tileset.AVATAR;
            return true;
        } else if (tiles[playerX - 1][playerY] == Tileset.PATH || tiles[playerX - 1][playerY] == Tileset.TARGET) {
            tiles[playerX][playerY] = FLOOR;
            playerX -= 1;
            tiles[playerX][playerY] = Tileset.AVATAR;
            return true;
        } else if (tiles[playerX + 1][playerY] == Tileset.PATH || tiles[playerX + 1][playerY] == Tileset.TARGET) {
            tiles[playerX][playerY] = FLOOR;
            playerX += 1;
            tiles[playerX][playerY] = Tileset.AVATAR;
            return true;
        }
        return false;
    }

    public TETile[][] getTiles() {
        return tiles;
    }

    public void saveWorld(Out out) {
        out.println(seed);
        out.println(playerX);
        out.println(playerY);
    }

    public record Point(int x, int y) {
    }

    public void shortestPath(int targetX, int targetY) {
        cleanPathAndTarget();
        if (tiles[targetX][targetY] != FLOOR) {
            return;
        }
        Deque<Point> queue = new ArrayDeque<Point>();
        Map<Point, Point> parent = new HashMap<>();

        Point start = new Point(playerX, playerY);
        Point goal = new Point(targetX, targetY);
        queue.addLast(start);
        parent.put(start, null);

        while (!queue.isEmpty()) {
            Point curr = queue.poll();
            if (curr.equals(goal)) {
                tiles[curr.x][curr.y] = Tileset.TARGET;
                curr = parent.get(curr);
                while (!curr.equals(start)) {
                    tiles[curr.x][curr.y] = Tileset.PATH;
                    curr = parent.get(curr);
                }
                return;
            }
            if (tiles[curr.x][curr.y + 1] == FLOOR) {
                Point up = new Point(curr.x, curr.y + 1);
                if (!parent.containsKey(up)) {
                    queue.addLast(up);
                    parent.put(up, curr);
                }
            }
            if (tiles[curr.x][curr.y - 1] == FLOOR) {
                Point down = new Point(curr.x, curr.y - 1);
                if (!parent.containsKey(down)) {
                    queue.addLast(down);
                    parent.put(down, curr);
                }
            }
            if (tiles[curr.x - 1][curr.y] == FLOOR) {
                Point left = new Point(curr.x - 1, curr.y);
                if (!parent.containsKey(left)) {
                    queue.addLast(left);
                    parent.put(left, curr);
                }
            }
            if (tiles[curr.x + 1][curr.y] == FLOOR) {
                Point right = new Point(curr.x + 1, curr.y);
                if (!parent.containsKey(right)) {
                    queue.addLast(right);
                    parent.put(right, curr);
                }
            }
        }
    }

    private void cleanPathAndTarget() {
        for (int x = 0; x < worldWidth; x++) {
            for (int y = 0; y < worldHeight; y++) {
                if (tiles[x][y] == Tileset.PATH || tiles[x][y] == Tileset.TARGET) {
                    tiles[x][y] = FLOOR;
                }
            }
        }
    }

    private void generate() {
        for (int x = 0; x < worldWidth; x++) {
            for (int y = 0; y < worldHeight; y++) {
                tiles[x][y] = BACKGROUND;
            }
        }

        generateFloor();
        generateWall();
    }

    private enum Direction {
        UP,
        DOWN,
        LEFT,
        RIGHT
    }

    private Direction getRandomDirection() {
        int choice = random.nextInt(4);
        switch (choice) {
            case 0:
                return Direction.UP;
            case 1:
                return Direction.DOWN;
            case 2:
                return Direction.LEFT;
            case 3:
                return Direction.RIGHT;
            default:
                return null;
        }
    }

    private Direction getReversedDirection(Direction d) {
        switch (d) {
            case DOWN:
                return Direction.UP;
            case LEFT:
                return Direction.RIGHT;
            case RIGHT:
                return Direction.LEFT;
            case UP:
                return Direction.DOWN;
            default:
                return null;
        }
    }

    private boolean checkTile(TETile[][] tiles, int x, int y, int width, int height) {
        if (x <= 0 || x >= worldWidth || y <= 0 || y >= worldHeight) {
            return false;
        }
        if (x + width >= worldWidth || y + height >= worldHeight) {
            return false;
        }
        for (int i = 0; i < width; i++) {
            for (int j = 0; j < height; j++) {
                if (tiles[x + i][y + j] != BACKGROUND) {
                    return false;
                }
            }
        }
        return true;
    }

    private void fillTile(TETile[][] tiles, TETile tetile, int x, int y, int width, int height) {
        for (int i = 0; i < width; i++) {
            for (int j = 0; j < height; j++) {
                tiles[x + i][y + j] = tetile;
            }
        }
    }

    private void generateHallwayAndRoom(TETile[][] tiles, int roomX, int zoomY, int roomWidth,
            int roomHeight,
            HashSet<Direction> blockedDirection) {
        int hallwayFailCount = 0;
        while (hallwayFailCount < FAIL_LIMIT && blockedDirection.size() < 4) {
            Direction to = getRandomDirection();
            if (blockedDirection.contains(to)) {
                continue;
            }
            int hallwayWidth, hallwayHeight;
            if (to == Direction.UP || to == Direction.DOWN) {
                hallwayWidth = 1;
                hallwayHeight = random.nextInt(MIN_HALLWAY_LENGTH, MAX_HALLWAY_LENGTH);
            } else {
                hallwayWidth = random.nextInt(MIN_HALLWAY_LENGTH, MAX_HALLWAY_LENGTH);
                hallwayHeight = 1;
            }
            int hallwayX, hallwayY;
            if (to == Direction.UP) {
                hallwayX = random.nextInt(roomX + 1, roomX + roomWidth - 2);
                hallwayY = zoomY + roomHeight;
            } else if (to == Direction.DOWN) {
                hallwayX = random.nextInt(roomX + 1, roomX + roomWidth - 2);
                hallwayY = zoomY - hallwayHeight;
            } else if (to == Direction.LEFT) {
                hallwayX = roomX - hallwayWidth;
                hallwayY = random.nextInt(zoomY + 1, zoomY + roomHeight - 2);
            } else {
                hallwayX = roomX + roomWidth;
                hallwayY = random.nextInt(zoomY + 1, zoomY + roomHeight - 2);
            }

            if (checkTile(tiles, hallwayX, hallwayY, hallwayWidth, hallwayHeight)) {
                int roomFailCount = 0;
                while (roomFailCount < FAIL_LIMIT) {
                    int newRoomWidth = random.nextInt(MIN_ROOM_WIDTH, MAX_ROOM_WIDTH);
                    int newRoomHeight = random.nextInt(MIN_ROOM_HEIGHT, MAX_ROOM_HEIGHT);
                    int newZoomX, newZoomY;
                    if (to == Direction.UP) {
                        newZoomX = hallwayX - random.nextInt(newRoomWidth);
                        newZoomY = hallwayY + hallwayHeight;
                    } else if (to == Direction.DOWN) {
                        newZoomX = hallwayX - random.nextInt(newRoomWidth);
                        newZoomY = hallwayY - newRoomHeight;
                    } else if (to == Direction.LEFT) {
                        newZoomX = hallwayX - newRoomWidth;
                        newZoomY = hallwayY - random.nextInt(newRoomHeight);
                    } else {
                        newZoomX = hallwayX + hallwayWidth;
                        newZoomY = hallwayY - random.nextInt(newRoomHeight);
                    }

                    if (checkTile(tiles, newZoomX, newZoomY, newRoomWidth, newRoomHeight)) {
                        fillTile(tiles, FLOOR, hallwayX, hallwayY, hallwayWidth, hallwayHeight);
                        fillTile(tiles, FLOOR, newZoomX, newZoomY, newRoomWidth, newRoomHeight);
                        blockedDirection.add(to);
                        HashSet<Direction> newBlockedDirection = new HashSet<>();
                        newBlockedDirection.add(getReversedDirection(to));
                        generateHallwayAndRoom(tiles, newZoomX, newZoomY, newRoomWidth, newRoomHeight,
                                newBlockedDirection);
                        break;
                    } else {
                        roomFailCount += 1;
                    }
                }

                if (roomFailCount == FAIL_LIMIT) {
                    hallwayFailCount += 1;
                }
            } else {
                hallwayFailCount += 1;
            }
        }
    }

    private int[] generateFloor() {
        // randomly generate the first room
        int tryCount = 0;
        while (tryCount < FAIL_LIMIT) {
            int roomX = random.nextInt((int) (worldWidth * 0.8));
            int roomY = random.nextInt((int) (worldHeight * 0.8));
            playerX = roomX;
            playerY = roomY;
            int roomWidth = random.nextInt(MIN_ROOM_WIDTH, MAX_ROOM_WIDTH);
            int roomHeight = random.nextInt(MIN_ROOM_HEIGHT, MAX_ROOM_HEIGHT);
            if (checkTile(tiles, roomX, roomY, roomWidth, roomHeight)) {
                fillTile(tiles, FLOOR, roomX, roomY, roomWidth, roomHeight);
                HashSet<Direction> blockedDirection = new HashSet<>();
                blockedDirection.add(getRandomDirection());
                generateHallwayAndRoom(tiles, roomX, roomY, roomWidth, roomHeight, blockedDirection);
                return new int[] { roomX, roomY };
            } else {
                tryCount += 1;
            }
        }
        IO.println("Failed to generate the world!");
        System.exit(1);
        return null;
    }

    private void generateWall() {
        for (int x = 0; x < worldWidth; x++) {
            for (int y = 0; y < worldHeight; y++) {
                if (tiles[x][y] == FLOOR) {
                    if (y + 1 < worldHeight && tiles[x][y + 1] == BACKGROUND) {
                        tiles[x][y + 1] = WALL;
                    }
                    if (0 <= y - 1 && tiles[x][y - 1] == BACKGROUND) {
                        tiles[x][y - 1] = WALL;
                    }
                    if (0 <= x - 1 && tiles[x - 1][y] == BACKGROUND) {
                        tiles[x - 1][y] = WALL;
                    }
                    if (x + 1 < worldWidth && tiles[x + 1][y] == BACKGROUND) {
                        tiles[x + 1][y] = WALL;
                    }

                    if (y + 1 < worldHeight && 0 <= x - 1 && tiles[x - 1][y + 1] == BACKGROUND) {
                        tiles[x - 1][y + 1] = WALL;
                    }
                    if (y + 1 < worldHeight && x + 1 < worldWidth && tiles[x + 1][y + 1] == BACKGROUND) {
                        tiles[x + 1][y + 1] = WALL;
                    }
                    if (0 <= y - 1 && 0 <= x - 1 && tiles[x - 1][y - 1] == BACKGROUND) {
                        tiles[x - 1][y - 1] = WALL;
                    }
                    if (0 <= y - 1 && x + 1 < worldWidth && tiles[x + 1][y - 1] == BACKGROUND) {
                        tiles[x + 1][y - 1] = WALL;
                    }
                }
            }
        }
    }
}
