package forge;

   
                                                                       
                                                                    
                                                               
   
public class Property {
	public String value;
	public String name;
	                                                        
	public String comment;

	public Property() {
	}

	public Property(String value) {
		this.value = value;
	}

	public int getInt() {
		try {
			return Integer.parseInt(value == null ? "0" : value.trim());
		} catch (NumberFormatException e) {
			return 0;
		}
	}

	public int getInt(int def) {
		try {
			return value == null ? def : Integer.parseInt(value.trim());
		} catch (NumberFormatException e) {
			return def;
		}
	}

	public boolean getBoolean(boolean def) {
		return value == null ? def : Boolean.parseBoolean(value);
	}

	public double getDouble(double def) {
		try {
			return value == null ? def : Double.parseDouble(value.trim());
		} catch (NumberFormatException e) {
			return def;
		}
	}

	public String getString() {
		return value;
	}
}
