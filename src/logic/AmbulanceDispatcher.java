package logic;

import exception.SCERSException;
import model.Ambulance;
import model.Emergency;
import repository.AmbulanceRepository;
import java.io.IOException;
import java.util.List;

/* Ambulance Dispatch subsystem: finds a free available ambulance and assigns it */
public class AmbulanceDispatcher {
    private final AmbulanceRepository ambulanceRepository;

    public AmbulanceDispatcher(AmbulanceRepository ambulanceRepository) {
        this.ambulanceRepository = ambulanceRepository;
    }

    /* Every ambulance that is available now */
    public List<Ambulance> checkAvailability() {
        return ambulanceRepository.findAvailable();
    }

    /* Assigns the first available ambulance to the emergency and returns it */
    public Ambulance assignAmbulance(Emergency emergency) throws SCERSException {
        List<Ambulance> available = checkAvailability();
        if (available.isEmpty()) {
            throw new SCERSException("No ambulance is available at the moment");
        }
        Ambulance ambulance = available.get(0);
        emergency.assignAmbulance(ambulance);
        save(ambulance);
        return ambulance;
    }

    /* Makes the ambulance available again once its emergency is done */
    public void releaseAmbulance(Ambulance ambulance) throws SCERSException {
        ambulance.release();
        save(ambulance);
    }

    public List<Ambulance> getAllAmbulances() {
        return ambulanceRepository.findAll();
    }

    private void save(Ambulance ambulance) throws SCERSException {
        try {
            ambulanceRepository.update(ambulance);
        } catch (IOException e) {
            throw new SCERSException("Could not save ambulance data: " + e.getMessage(), e);
        }
    }
}