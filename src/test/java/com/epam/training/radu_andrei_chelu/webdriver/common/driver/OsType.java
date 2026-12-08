package com.epam.training.radu_andrei_chelu.webdriver.common.driver;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Locale;

public enum OsType{
    WINDOWS, UBUNTU, FEDORA;

    public static OsType detect(){
        String os = System.getProperty("os");
        if(os != null && !os.isBlank()){
            return OsType.valueOf(os.trim().toUpperCase(Locale.ROOT));
        }

        os = System.getProperty("os.name");

        List<String> osName = List.of(os.split(" "));
        if(osName.getFirst().toLowerCase(Locale.ROOT).equals("windows")){
            return OsType.WINDOWS;
        }

        try{
            List<String> osReleaseLines = Files.readAllLines(Path.of("/etc/os-release"));
            for( int i = 0; i < osReleaseLines.size(); i++ ){
                String line = osReleaseLines.get(i);

                if(line.startsWith("ID=")){
                    String id = line.substring("ID=".length());

                    return switch(id.replace("\"", "")){
                        case "ubuntu" -> OsType.UBUNTU;
                        case "fedora" -> OsType.FEDORA;

                        default -> throw new IllegalStateException("Unsupported Linux Distro: " + id);
                    };
                }
            }
        }
        catch(IOException e){
            throw new IllegalStateException("Could not read '/etc/os-release'", e);
        }

        throw new IllegalStateException("Unsupported OS");
    }
}