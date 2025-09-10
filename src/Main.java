import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Scanner;
import java.util.Stack;

import com.opencsv.CSVReader;
import com.opencsv.exceptions.CsvValidationException;

public class Main {

	public static void main(String[] args) {
		Map<String, Airport> airports = readAirports("dataset/airports.dat");
		Map<String, List<String>> routes = readRoutes("dataset/routes.dat");

		Scanner scanner = new Scanner(System.in);
		String source, dest;
		int limit;
		do {
			System.out.println("Enter the start airport code (IATA or ICAO): ");
			source = scanner.nextLine().trim();

			System.out.println("Enter the destination airport code (IATA or ICAO): ");
			dest = scanner.nextLine().trim();

			if (airports.get(source) == null) {
				System.out.println("Invalid source airport code.");
			}

			if (airports.get(dest) == null) {
				System.out.println("Invalid destination airport code.");
			}

		} while (airports.get(source) == null || airports.get(dest) == null);

		System.out.println("Enter the maximum number of paths to find: ");
		while (!scanner.hasNextInt()) {
			System.out.println("Invalid input.");
			scanner.next();
		}

		limit = scanner.nextInt();
		scanner.nextLine();

		List<String> onePath = findPath(routes, source, dest);
		if (onePath == null)
			System.out.println("There is no path from " + source + " to " + dest);
		else {
			System.out.println(
					"Path from " + source + " to " + dest + " has a length of "
			+ (onePath.size() - 1) + ", path=" + onePath);
			findAllPaths(routes, source, dest, limit, "paths/" + source + "to" +
					dest + ".txt");
		}
		scanner.close();

	}

	private static Map<String, Airport> readAirports(String filename) {
		Map<String, Airport> airports = new HashMap<>();
		try (CSVReader csvReader = new CSVReader(new FileReader(filename))) {
			String[] data;
			while ((data = csvReader.readNext()) != null) {
				if (data.length < 14)
					continue;
				int id = Integer.parseInt(data[0]);
				String code = data[4];
				if (code.equals("N")) {
					code = data[5];
				}
				if (code.equals("N")) {
					code = data[1];
				}
				Airport a = new Airport(id, code);
				airports.put(code, a);
			}
		} catch (IOException | CsvValidationException ex) {
			ex.printStackTrace();
		}
		return airports;
	}

	private static Map<String, List<String>> readRoutes(String filename) {
		Map<String, List<String>> routes = new HashMap<>();
		String line;
		try (BufferedReader br = new BufferedReader(new FileReader(filename))) {
			while ((line = br.readLine()) != null) {
				String[] data = line.split(",");
				if (data.length < 9)
					continue;
				String source = data[2];
				String dest = data[4];

				List<String> l = routes.getOrDefault(source, new ArrayList<>());
				l.add(dest);
				routes.put(source, l);
			}
		} catch (IOException ex) {
			ex.printStackTrace();
		}
		return routes;
	}

	public static List<String> findPath(Map<String, List<String>> graph, String start, String end) {
		List<String> visited = new ArrayList<>();
		List<String> path = new ArrayList<>();
		visited.add(start);
		if (findPath(graph, start, end, visited, path))
			return path;
		return null;
	}

	private static boolean findPath(Map<String, List<String>> graph, String curr, String end, List<String> visited,
			List<String> path) {
		path.add(curr);
		if (curr.equals(end)) {
			return true;
		}
		for (String s : graph.getOrDefault(curr, new ArrayList<>())) {
			if (visited.contains(s))
				continue;
			visited.add(s);
			if (findPath(graph, s, end, visited, path))
				return true;
		}
		path.remove(path.size() - 1);
		return false;
	}

	public static void findAllPaths(Map<String, List<String>> graph, String start, 
			String end, int limit, String fileName) {
		File file = new File(fileName);
		File parentDir = file.getParentFile();

		if (parentDir != null && !parentDir.exists()) {
			parentDir.mkdirs();
		}

		try (BufferedWriter writer = new BufferedWriter(new FileWriter(file))) {
			int pathCount = 0;
			int depth = 0;
			while (pathCount < limit) {
				pathCount = findPathsAtDepth(graph, start, end, writer, limit, depth,
						pathCount);
				depth++;
				if (depth > graph.size()) {
					break;
				}
			}
			if (pathCount >= limit) {
				System.out.println("Number of paths exceeds the limit of: " + limit);
			}
		} catch (IOException e) {
			e.printStackTrace();
		}
		System.out.println("Search done!");
	}

	private static int findPathsAtDepth(Map<String, List<String>> graph, String start, 
			String end, BufferedWriter writer, int limit, int depth, int pathCount) 
					throws IOException {
		Stack<List<String>> stack = new Stack<>();
		List<String> initialPath = new ArrayList<>();
		initialPath.add(start);
		stack.push(initialPath);

		while (!stack.isEmpty()) {
			List<String> currentPath = stack.pop();
			if (currentPath.size() - 1 > depth) {
				continue;
			}
			String currentNode = currentPath.get(currentPath.size() - 1);
			
			if (currentNode.equals(end) && (currentPath.size() - 1) == depth) {
				pathCount++;
				writePathToFile(writer, currentPath, pathCount);
				if (pathCount >= limit) {
					return pathCount;
				}
			} else {
				for (String neighbor : graph.getOrDefault(currentNode, new ArrayList<>())) {
					if (!currentPath.contains(neighbor)) {
						List<String> newPath = new ArrayList<>(currentPath);
						newPath.add(neighbor);
						stack.push(newPath);
					}
				}
			}
		}
		return pathCount;
	}

	private static void writePathToFile(BufferedWriter writer, List<String> path, 
			int num) throws IOException {
		writer.write("Path number: " + num);
		writer.newLine();
		writer.write("Path legth: " + (path.size() - 1));
		writer.newLine();
		writer.write(String.join(" -> ", path));
		writer.newLine();
	}

}
