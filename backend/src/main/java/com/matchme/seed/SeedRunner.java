package com.matchme.seed;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

@Component
public class SeedRunner implements ApplicationRunner {

    private final SeedService seedService;

    public SeedRunner(SeedService seedService) {
        this.seedService = seedService;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (args.containsOption("drop")) {
            int removed = seedService.drop();
            System.out.println("Seed data removed: " + removed + " users.");
        }

        if (args.containsOption("seed")) {
            if (seedService.alreadySeeded()) {
                System.out.println("Seed data is already loaded. Run with --drop first to remove it.");
                return;
            }
            int count = parseCount(args.getOptionValues("seed"));
            seedService.seed(count);
            System.out.println("Seed data loaded: " + count + " adopters and " + count + " dogs. "
                    + "Log in with adopter1" + SeedService.EMAIL_SUFFIX + " or dog1" + SeedService.EMAIL_SUFFIX
                    + ", password: " + SeedService.PASSWORD);
        }
    }

    // --seed or --seed=100: without a number it is 100
    private static int parseCount(java.util.List<String> values) {
        if (values == null || values.isEmpty() || values.get(0) == null || values.get(0).isBlank()) {
            return 100;
        }
        try {
            int count = Integer.parseInt(values.get(0).trim());
            return Math.max(1, Math.min(count, 1000));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("--seed needs a number, for example --seed=100");
        }
    }
}