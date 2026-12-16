package com.models;

import com.DAO.*;

public class Admin {
    public void approveDoctor(int doctorId){
        // System.out.println(doctorId);
        System.out.println(new VetDAO().activateVet(doctorId));
    }

    public void removeDoctor(int doctorId){
        new VetDAO().deactivateVet(doctorId);
    }

    public void addServices(){

    }

    public void removeServices(){

    }

    public void manageUsers(){

    }
}
