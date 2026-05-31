package patterns.command;

import models.City;
import repository.CityRepository;

public class RemoveCityCommand implements Command {
    private City city;

    public RemoveCityCommand(City city) {
        this.city = city;
    }

    @Override
    public void execute() {
        CityRepository.getInstance().removeCity(city);
    }

    @Override
    public void undo() {
        CityRepository.getInstance().addCity(city);
    }
}
