package com.models;
import com.DAO.*;

public class Owner {
    int ownerId;

    Boolean registerPet(){
        return false;
    }

    void viewPets(){
        PetDAO obj = new PetDAO();
        obj.getPetsByOwner(this.ownerId);
    }

    void removePet(){

    }

    void bookAppointments(){
        
    }

    void viewVaccinationSchedule(){

    }

}
