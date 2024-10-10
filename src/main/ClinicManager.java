package main;


import java.util.Scanner;
import java.util.StringTokenizer;
import util.List;
import java.io.File;

import util.*;
import persons.*;


public class ClinicManager {
    private List<Appointment> Appointments;
    private List<Provider> Providers;

    public ClinicManager() {
        Appointments = new List<>();
        Providers = new List<>();

    }
    public void run(){
        File a = new File("src/providers.txt");
    }
    private void loadProviders(String filename){
        try{
            Scanner scanner = new Scanner(new File(filename));
            while(scanner.hasNextLine()){

            }
            scanner.close();
        }catch(Exception e){
            System.out.println("Error loading providers: " + e.getMessage());
        }
    }
    private void loadDoctors(){

    }
    private void loadTechnicians(){

    }
}
