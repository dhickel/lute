<?xml version='1.0' encoding='utf-8'?>
<tileset version="1.10" name="harbor-settlement-piers" columns="0" tilewidth="128" tileheight="143" tilecount="5">
  <grid orientation="orthogonal" width="1" height="1" />
  <tile id="0">
    <properties>
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="0" type="int" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/harbor-settlement-dock-straight-run.png" width="64" height="64" />
  </tile>
  <tile id="1">
    <properties>
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="0" type="int" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/harbor-settlement-dock-finger-tip.png" width="64" height="112" />
  </tile>
  <tile id="2" type="PhysicObject">
    <properties>
      <property name="atlasKey" value="harbor-settlement-dock-crosshead" />
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="0" type="int" />
      <property name="footprintKind" value="ellipse" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/harbor-settlement-dock-crosshead.png" width="128" height="143" />
    <objectgroup draworder="index">
      <object id="1" name="contact" type="round" x="4" y="113" width="11" height="8">
        <ellipse />
      </object>
    </objectgroup>
  </tile>
  <tile id="3" type="PhysicObject">
    <properties>
      <property name="atlasKey" value="harbor-settlement-dock-lading-bay" />
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="0" type="int" />
      <property name="footprintKind" value="mixed" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/harbor-settlement-dock-lading-bay.png" width="128" height="109" />
    <objectgroup draworder="index">
      <object id="1" name="contact" type="foundation" x="4" y="38" width="52" height="23" />
      <object id="2" name="contact" type="round" x="54" y="62" width="11" height="8">
        <ellipse />
      </object>
    </objectgroup>
  </tile>
  <tile id="4" type="PhysicObject">
    <properties>
      <property name="atlasKey" value="harbor-settlement-quay-step-landing" />
      <property name="reserveImage" value="true" type="bool" />
      <property name="spacingPx" value="0" type="int" />
      <property name="footprintKind" value="rectangle" />
    </properties>
    <image source=".art/field-atlas-22b1765bc634/harbor-settlement-quay-step-landing.png" width="128" height="131" />
    <objectgroup draworder="index">
      <object id="1" name="contact" type="foundation" x="81" y="45" width="39" height="18" />
    </objectgroup>
  </tile>
</tileset>
