<?xml version='1.0' encoding='utf-8'?>
<tileset version="1.10" name="harbor-settlement-coping" columns="0" tilewidth="128" tileheight="73" tilecount="2">
  <grid orientation="orthogonal" width="1" height="1" />
  <tile id="0" type="PhysicObject">
    <properties>
      <property name="atlasKey" value="harbor-settlement-quay-wall-run" />
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="0" type="int" />
      <property name="footprintKind" value="rectangle" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/harbor-settlement-quay-wall-run.png" width="128" height="73" />
    <objectgroup draworder="index">
      <object id="1" name="contact" type="foundation" x="0" y="44" width="128" height="24" />
    </objectgroup>
  </tile>
  <tile id="1" type="PhysicObject">
    <properties>
      <property name="atlasKey" value="harbor-settlement-quay-wall-culvert" />
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="0" type="int" />
      <property name="footprintKind" value="rectangle" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/harbor-settlement-quay-wall-culvert.png" width="96" height="73" />
    <objectgroup draworder="index">
      <object id="1" name="contact" type="foundation" x="0" y="44" width="96" height="24" />
    </objectgroup>
  </tile>
</tileset>
