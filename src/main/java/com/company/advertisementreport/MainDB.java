package com.company.advertisementreport;

import java.io.IOException;
import java.io.InputStream;
import java.util.List;
import java.util.Properties;

import org.apache.commons.cli.CommandLine;
import org.apache.commons.cli.CommandLineParser;
import org.apache.commons.cli.DefaultParser;
import org.apache.commons.cli.HelpFormatter;
import org.apache.commons.cli.Option;
import org.apache.commons.cli.Options;
import org.apache.commons.cli.ParseException;

import com.company.advertisementreport.dao.ClickDao;
import com.company.advertisementreport.dao.ImpressionDao;
import com.company.advertisementreport.dto.MetricDTO;
import com.company.advertisementreport.repository.ReportRepo;
import com.company.advertisementreport.service.LoadFileAndSaveToDb;
import com.company.advertisementreport.service.ReportService;

public class MainDB {
	public static void main(String[] args) throws IOException {
		Options options = new Options();
		options.addOption(Option.builder("i").longOpt("impressions").hasArg().required(true)
				.desc("Comma-separated impression JSON files").get());
		options.addOption(Option.builder("c").longOpt("clicks").hasArg().required(true)
				.desc("Comma-separated click JSON files").get());
		options.addOption(Option.builder().longOpt("out-metrics").hasArg().required(false)
				.desc("Output metrics file (default: metrics.json)").get());
		options.addOption(Option.builder().longOpt("out-recomm").hasArg().required(false)
				.desc("Output recommendations file (default: recommendations.json)").get());

		CommandLineParser parser = new DefaultParser();
		CommandLine cmd;
		try {
			cmd = parser.parse(options, args);
		} catch (ParseException e) {
			System.err.println("Argument parse error: " + e.getMessage());
			new HelpFormatter().printHelp("ads-analytics", options);
			return;
		}

		Properties properties = loadProperties();

		if (properties.getProperty("dropandcreate").equalsIgnoreCase("true")) {
			ClickDao.dropTable();
			ImpressionDao.dropTable();
		}

		String impressionsArg = cmd.getOptionValue("impressions");
		String clicksArg = cmd.getOptionValue("clicks");

		int cimp = LoadFileAndSaveToDb.loadImpressions(impressionsArg);
		int cclk = LoadFileAndSaveToDb.loadClicks(clicksArg);

		ReportRepo reportRepo = new ReportRepo();
		List<MetricDTO> metricDTOs = reportRepo.getMetricsByAppAndCountry();
		ReportService.printMetricsTable(metricDTOs);
		ReportService.exportMetricsTable("test.json", metricDTOs);
		
		
//		List<AdvertiserRecommendationDTO> advertiserRecommendationDTOs = reportRepo.getAdvertiserRecommendation();
//		System.out.println(advertiserRecommendationDTOs.size());
	}

	public static Properties loadProperties() {
		Properties properties = new Properties();
		try (InputStream input = Thread.currentThread().getContextClassLoader()
				.getResourceAsStream("database.properties");) {
			if (input == null) {
				throw new RuntimeException("database.properties file not found in classpath");
			}
			properties.load(input);
		} catch (IOException e) {
			throw new RuntimeException("Error loading database properties", e);
		}
		return properties;
	}
}
