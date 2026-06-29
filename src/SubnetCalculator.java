import java.util.Scanner;

public class SubnetCalculator {

    public static void main(String[] args) {

        String ipAddress;
        int cidrPrefix;

        // --- CLI MODE ---
        if (args.length == 2) {
            ipAddress = args[0];

            try {
                cidrPrefix = Integer.parseInt(args[1]);
            } catch (NumberFormatException e) {
                System.out.println("Error: CIDR must be a number.");
                return;
            }

        // --- HELP ---
        } else if (args.length == 1 && args[0].equalsIgnoreCase("--help")) {
            printHelp();
            return;

        // --- INTERACTIVE MODE ---
        } else {
            Scanner input = new Scanner(System.in);

            System.out.print("Enter IP address (e.g. 192.168.1.10): ");
            ipAddress = input.nextLine();

            System.out.print("Enter subnet mask (CIDR, e.g. 24): ");
            while (!input.hasNextInt()) {
                System.out.print("Invalid input. Enter a number: ");
                input.next();
            }
            cidrPrefix = input.nextInt();

            input.close();
        }

        // --- VALIDATION ---
        if (!isValidIp(ipAddress)) {
            System.out.println("Error: Invalid IP address format.");
            return;
        }

        if (cidrPrefix < 0 || cidrPrefix > 32) {
            System.out.println("Error: CIDR must be between 0 and 32.");
            return;
        }

        // --- CALCULATION ---
        int ipAsInt = convertIpToInt(ipAddress);
        int subnetMask = convertCidrToMask(cidrPrefix);

        int networkAddress = ipAsInt & subnetMask;
        int broadcastAddress = networkAddress | ~subnetMask;

        // --- OUTPUT ---
        System.out.println("\n--- SUBNET RESULTS ---");
        System.out.println("IP address:        " + ipAddress + "/" + cidrPrefix);
        System.out.println("Subnet mask:       " + convertIntToIp(subnetMask));
        System.out.println("Network address:   " + convertIntToIp(networkAddress));
        System.out.println("Broadcast address: " + convertIntToIp(broadcastAddress));

        if (cidrPrefix < 31) {
            System.out.println("First host:        " + convertIntToIp(networkAddress + 1));
            System.out.println("Last host:         " + convertIntToIp(broadcastAddress - 1));

            int totalHosts = (int) Math.pow(2, 32 - cidrPrefix);
            System.out.println("Usable hosts:      " + (totalHosts - 2));
        } else if (cidrPrefix == 31) {
            System.out.println("Point-to-point subnet (2 usable addresses)");
        } else {
            System.out.println("Single host subnet");
        }
    }

    // --- HELP MESSAGE ---
    public static void printHelp() {
        System.out.println("Usage:");
        System.out.println("  java SubnetCalculator <IP> <CIDR>");
        System.out.println("Example:");
        System.out.println("  java SubnetCalculator 192.168.1.10 24");
        System.out.println("\nOr run without arguments for interactive mode.");
    }

    // --- VALIDATION ---
    public static boolean isValidIp(String ip) {
        String[] parts = ip.split("\\.");

        if (parts.length != 4) return false;

        for (String part : parts) {
            try {
                int num = Integer.parseInt(part);
                if (num < 0 || num > 255) return false;
            } catch (NumberFormatException e) {
                return false;
            }
        }
        return true;
    }

    // --- CONVERSIONS ---
    public static int convertIpToInt(String ipAddress) {
        String[] octets = ipAddress.split("\\.");
        int result = 0;

        for (int i = 0; i < 4; i++) {
            result = result << 8;
            result |= Integer.parseInt(octets[i]);
        }

        return result;
    }

    public static String convertIntToIp(int ip) {
        return ((ip >> 24) & 0xFF) + "." +
               ((ip >> 16) & 0xFF) + "." +
               ((ip >> 8) & 0xFF) + "." +
               (ip & 0xFF);
    }

    public static int convertCidrToMask(int cidrPrefix) {
        return (int) (0xFFFFFFFFL << (32 - cidrPrefix));
    }
}