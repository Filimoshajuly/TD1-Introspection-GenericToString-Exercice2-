package miage.TDIntrospection;

import miage.exemple.Adresse;
import miage.exemple.Etudiant;
import miage.exemple.Personne;
import java.lang.reflect.Array;
import java.lang.reflect.Field;

/**
 * @author Fr�d�ric Mallet et Philippe Lahire
 * 
 */
public class GenericToString2 {
	StringBuffer sb;

	public String toString(Object o) {
		return toString(o, 1);
	}

	public String toString(Object o, int profondeur) {
		sb = new StringBuffer();
		buildString(o, profondeur);
		return sb.toString();
	}

	private void buildString(Object o, int profondeur) {
		if (o == null) {
			sb.append("null");
			return;
		}
		if (profondeur <= 0) {
			sb.append(o.toString());
			return;
		}

		// Traitement des tableaux
		if (o.getClass().isArray()) {
			sb.append("[");
			int length = Array.getLength(o);
			for (int i = 0; i < length; i++) {
				if (i > 0)
					sb.append(", ");
				buildString(Array.get(o, i), profondeur - 1);
			}
			sb.append("]");
			return;
		}

		// Traitement des wrappers et types simples
		if (o instanceof Integer || o instanceof Double || o instanceof Float ||
				o instanceof Long || o instanceof Boolean || o instanceof Character ||
				o instanceof Byte || o instanceof Short ||
				o instanceof String || o.getClass().isPrimitive()) {
			sb.append(o.toString());
			return;
		}

		// Classes système - utiliser toString() normal
		if (o.getClass().getName().startsWith("java.")) {
			sb.append(o.toString());
			return;
		}

		// Traitement des objets complexes
		Class<?> clazz = o.getClass();
		sb.append(clazz.getSimpleName()).append(" {");

		Field[] fields = clazz.getDeclaredFields();
		boolean firstField = true;

		for (Field field : fields) {
			// Ignorer les champs statiques
			if (java.lang.reflect.Modifier.isStatic(field.getModifiers())) {
				continue;
			}

			if (!firstField)
				sb.append(", ");
			firstField = false;

			sb.append(field.getName()).append(": ");

			try {
				field.setAccessible(true);
				Object value = field.get(o);

				// Éviter la récursion infinie
				if (value == o) {
					sb.append("[self-reference]");
				} else {
					buildString(value, profondeur - 1);
				}
			} catch (IllegalAccessException e) {
				sb.append("[ACCÈS REFUSÉ]");
			} catch (Exception e) {
				sb.append("[ERREUR: ").append(e.getMessage()).append("]");
			}
		}

		sb.append("}");
	}

	//

	static public void main(String[] args) {
		Adresse a = new Adresse("Nice", "Valrose", 28);
		Personne p = new Personne("Martin", "jean", a);
		Personne m = new Personne("Martin", "jeanne", a);
		Etudiant e = new Etudiant("Dupond", 15, p, m);
		System.out.println("classic:" + e.toString());
		System.out.println("deep:" + new GenericToString2().toString(e, 4));

		Object o2 = new Object() {
			Object[] t = { new Adresse("Marseille", "le vieux port", 24), null, new int[] { 23, 24 } };
			private int v = 12;
			String nom = "Paul";
			Object self = this;
		};
		System.out.println("classic:" + o2.toString());

		System.out.println("deep: " + new GenericToString2().toString(o2, 3));
		System.out.println("deep: " + new GenericToString2().toString(o2, 4));
	}
}
