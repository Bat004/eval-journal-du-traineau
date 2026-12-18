package journaldutraineau;

import java.nio.file.Path;

public final class Main {
    private Main() {
    }

    public static void main(String[] args) {
        Path input = args.length > 0 ? Path.of(args[0]) : Path.of("livraisons.csv");
        DeliveryFileReader reader = new DeliveryFileReader(new DeliveryLineParser());
        DeliveryFileReader.ReadResult readResult = reader.read(input);

        if (readResult instanceof DeliveryFileReader.ReadFailure failure) {
            System.err.println("Impossible de lire le fichier : " + failure.reason().name().toLowerCase());
            System.exit(1);
            return;
        }

        DeliveryFileReader.ReadSuccess success = (DeliveryFileReader.ReadSuccess) readResult;
        NightReportCalculator.NightReport report = new NightReportCalculator().calculate(success);
        System.out.println(new ReportFormatter().format(report));
    }
}
