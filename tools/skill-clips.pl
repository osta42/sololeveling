#!/usr/bin/perl
# Our own first-person arm motions for the weapon skills, from the pose table tools/skill-clips.txt to the clip file Punchy reads:
#   perl tools/skill-clips.pl tools/skill-clips.txt src/main/resources/assets/solo_leveling/punchy/animations/skills.json
# Table: "clip NAME SECONDS [hold|loop]", then a line per key: "TIME [R x y z] [M x y z] [G x y z] [C x y z] [l...] [curve]".
#   R turn of the arm, M where the hand is (x+ to the middle, y+ up, z- forward, in pixels), G turn of the weapon in the hand
#   (x+ the tip forward, y+ the tip to the right, z a roll about the blade), C turn of the view (x+ down). Lower case r m g: the other arm.
#   All from rest. A part left out keeps what it had. The curve (easings.net) shapes the way to that key.
#   P x y z beside a G: the turn up to that moment, for a jump between two turns that look the same.
# Each clip is written for the right hand and, mirrored, for the left. Format: https://wiki.punchymod.com/punchy/animations/reference
use strict; use warnings;
my ($in, $out) = @ARGV; my (@clips, $c);
open my $f, '<', $in or die "$in: $!";
while (<$f>) {
   s/\r?\n//; s/#.*//; next unless /\S/;
   my @w = split ' ';
   if ($w[0] eq 'clip') { $c = {name => $w[1], length => $w[2], mode => $w[3] // '', keys => [], last => {}}; push @clips, $c; next; }
   my %k = (t => shift @w);
   while (@w) {
      my $p = shift @w;
      if ($p =~ /^[RMGCPrmg]$/) { $k{$p} = [splice @w, 0, 3]; die "$.: three numbers after $p" if @{$k{$p}} != 3; }
      elsif ($p =~ /^ease/) { $k{ease} = $p; } else { die "$.: what is $p"; }
   }
   $c->{last}{$_} = $k{$_} for grep { $k{$_} } qw(R M G C r m g);
   $k{$_} //= $c->{last}{$_} // [0, 0, 0] for qw(R M G C r m g);
   push @{$c->{keys}}, \%k;
}
sub bone { my ($c, $flip, %part) = @_; my @ch;
   for my $kind (sort keys %part) { my $p = $part{$kind};
      next unless grep { my $k = $_; grep { $_ != 0 } @{$k->{$p}} } @{$c->{keys}};
      my @keys = map { my @v = @{$_->{$p}};
         @v = $kind eq 'position' ? (-$v[0], $v[1], $v[2]) : ($v[0], -$v[1], -$v[2]) if $flip;
         my $was = $p eq 'G' && $_->{P} ? '"pre":[' . join(',', $_->{P}[0] + 0, map { ($flip ? -1 : 1) * $_ + 0 } @{$_->{P}}[1, 2]) . '],' : '';
         sprintf '"%.3f":{%s"post":[%s],"lerp_mode":"%s"%s}', $_->{t}, $was, join(',', map { $_ + 0 } @v), $_->{ease} ? 'linear' : 'catmullrom', $_->{ease} ? qq(,"easing":"$_->{ease}") : '' } @{$c->{keys}};
      push @ch, qq("$kind":{) . join(',', @keys) . '}'; }
   return @ch ? '{' . join(',', @ch) . '}' : ''; }
my @o;
for my $c (@clips) { for my $left (0, 1) {
   my ($a, $b) = $left ? ('left', 'right') : ('right', 'left'); my %b;
   $b{"${a}_arm"} = bone($c, $left, rotation => 'R', position => 'M'); $b{"itemgrip_$a"} = bone($c, $left, rotation => 'G');
   $b{"${b}_arm"} = bone($c, !$left ? 1 : 0, rotation => 'r', position => 'm'); $b{"itemgrip_$b"} = bone($c, !$left ? 1 : 0, rotation => 'g'); # written as for the right arm
   $b{camera} = bone($c, $left, rotation => 'C');
   my $both = $b{"${b}_arm"} ? 'dual_handed;' : '';
   $b{"${a}_arm"} ||= '{"rotation":{"0.000":[0,0,0]}}';
   my $mode = $c->{mode} eq 'hold' ? '"loop":"hold_on_last_frame",' : $c->{mode} eq 'loop' ? '"loop":true,' : '';
   push @o, qq("sololeveling_$c->{name}_$a":{"animation_length":$c->{length},$mode"timeline":{"0.0":"${both}anim_speed_1;use_keyframes_v2;"},"bones":{) . join(',', map { qq("$_":$b{$_}) } grep { $b{$_} } sort keys %b) . '}}';
} }
open my $g, '>', $out or die "$out: $!"; print $g "{\"format_version\":\"1.8.0\",\"animations\":{\n", join(",\n", @o), "\n}}\n"; close $g;
print scalar(@clips), " clips\n";
