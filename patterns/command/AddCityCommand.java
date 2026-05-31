package patterns.command;

import models.City;
import repository.CityRepository;

public class AddCityCommand implements Command {
    private City city;

    public AddCityCommand(City city) {
        this.city = city;
    }

    @Override
    public void execute() {
        CityRepository.getInstance().addCity(city);
    }

    @Override
    public void undo() {
        CityRepository.getInstance().removeCity(city);
    }
}
