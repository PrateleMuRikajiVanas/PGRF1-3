# **Cvičení 10 - 3D tělesa, transformace a kamera**

## **A) 3D tělesa**

Ze seznamu 3D těles vyberte a implementujte alespoň tři různá tělesa, přičemž každé musí pocházet z jiné skupiny. Šipka, krychle a trojúhelník vytvořené na cvičení se do požadovaného počtu nezapočítávají.

- Každé těleso implementujte jako samostatnou třídu odvozenou od třídy `Solid`.
- Vrcholy tělesa definujte pomocí objektů `Point3D` a uložte je do `VertexBuffer`.
- Hrany tělesa definujte v `IndexBuffer` pomocí dvojic indexů příslušných vrcholů.
- Vytvořená tělesa přidejte do scény a vykreslete je v podobě drátového modelu (*wireframe*).
- Rozmístěte jednotlivá tělesa ve scéně tak, aby byla vzájemně rozlišitelná.

## **B) Modelovací transformace**

Implementujte následující modelovací transformace, které bude možné aplikovat nezávisle na každé těleso ve scéně:

- Posunutí (*translation*).
- Otočení (*rotation*).
- Změna měřítka (*scaling*).

Zajistěte možnost výběru aktivního tělesa kliknutím myši. Vybrané těleso barevně odlište od ostatních, například žlutou barvou. Následně aplikujte transformace pouze na aktivní těleso.

Každé těleso musí disponovat vlastní modelovací maticí, která reprezentuje jeho aktuální transformaci. Transformace aplikujte prostřednictvím této matice, nikoliv přímou úpravou původních souřadnic vrcholů.

Příklad sestavení a aplikace modelovací matice:

```
Mat4 model = new Mat4RotZ(angle).mul(new Mat4Transl(x, y, z));
Point3D transformedPoint = point.mul(model);
```

V uvedeném příkladu se bod nejprve otočí kolem osy Z a následně posune. Při skládání jednotlivých transformací věnujte pozornost pořadí násobení transformačních matic.

## **C) Kamera a projekce**

Rozšiřte vykreslovací systém o ovládání kamery a možnost změny typu projekce.